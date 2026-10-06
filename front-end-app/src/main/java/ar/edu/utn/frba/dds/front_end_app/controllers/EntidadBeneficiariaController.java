package ar.edu.utn.frba.dds.front_end_app.controllers;

import ar.edu.utn.frba.dds.front_end_app.dto.CategoriaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.CategoriaResponseSinSubcategoria;
import ar.edu.utn.frba.dds.front_end_app.dto.SubcategoriaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonacionResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.NecesidadDTO;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.NecesidadRequest;
import ar.edu.utn.frba.dds.front_end_app.exceptions.ValidationException;
import ar.edu.utn.frba.dds.front_end_app.services.DonacionService;
import ar.edu.utn.frba.dds.front_end_app.services.EntidadBeneficiariaServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@RequestMapping("/entidadBeneficiaria")
@Controller
public class EntidadBeneficiariaController {
  private final EntidadBeneficiariaServiceImpl entidadBeneficiariaService;
  private final DonacionService donacionService;
  public EntidadBeneficiariaController(EntidadBeneficiariaServiceImpl entidadBeneficiariaService, DonacionService donacionService) {
    this.entidadBeneficiariaService = entidadBeneficiariaService;
    this.donacionService = donacionService;
  }

  @GetMapping("")
  public String home(Model model) {
    return "redirect:/entidadBeneficiaria/misNecesidades";
  }


  @GetMapping("/donacionesAsignadas")
  public String donacionesAsignadas(Model model, HttpSession session){
    long id = Long.parseLong(session.getAttribute("idEntidad").toString());
    List<DonacionResponse> donaciones = entidadBeneficiariaService.getDonacionesByIdEntidad(id);
    model.addAttribute("titulo", "Donaciones asignadas");
    model.addAttribute("vistaActual", "donacionesAsignadas");
    model.addAttribute("donaciones",donaciones);
    return "entidadBeneficiaria/donacionesAsignadas";
  }
  @GetMapping("/misNecesidades")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') or hasAnyAuthority('VER_MIS_NECESIDADES')")
  public String misNecesidades(Model model, Authentication authentication, HttpSession session) {
    long id = Long.parseLong(session.getAttribute("idEntidad").toString());
    List<NecesidadDTO>  necesidades = entidadBeneficiariaService.getNecesidadesByIdEntidad(id);
    model.addAttribute("titulo", "Mis necesidades");
    model.addAttribute("vistaActual", "misNecesidades");
    model.addAttribute("necesidades",necesidades);
    return "entidadBeneficiaria/misNecesidades";
  }

  @GetMapping("/nuevaNecesidad")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') or hasAnyAuthority('CREAR_NECESIDAD')")
  public String nuevaNecesidad(Model model, HttpSession session) {
    long id = Long.parseLong(session.getAttribute("idEntidad").toString());
    List<CategoriaResponseSinSubcategoria> categorias = entidadBeneficiariaService.getCategorias();
    model.addAttribute("titulo", "Nueva necesidad");
    model.addAttribute("vistaActual", "nuevaNecesidad");
    model.addAttribute("necesidad", new NecesidadRequest());
    model.addAttribute("categorias", categorias);
    return "entidadBeneficiaria/nuevaNecesidad";
  }
  @PostMapping("/crearNecesidad")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') or hasAnyAuthority('CREAR_NECESIDAD')")
  public String crearNecesidad(HttpSession session, @ModelAttribute("necesidad") NecesidadRequest necesidad,
                               BindingResult bindingResult, Model model, @RequestParam(value = "categoriaId", required = false) Long categoriaId,
                               @RequestParam(value = "dias", required = false) Integer diasSeleccionados,
                               @RequestParam(value = "meses", required = false) Long mesesSeleccionados,
                               @RequestParam(value = "anios", required = false) Long aniosSeleccionados,
                               @RequestParam(value = "cantidadPreConversion", required = false) Long cantidadSeleccionada,
                               @RequestParam(value = "unidad", required = false) String unidadSeleccionada)
  {
    try{
      long entidadId = Long.parseLong(session.getAttribute("idEntidad").toString());
      System.out.println(necesidad);
      entidadBeneficiariaService.crearNecesidad(entidadId, necesidad);
    }
    catch (ValidationException e){
      convertirValidationExceptionABindingResult(e,bindingResult);
      List<CategoriaResponseSinSubcategoria> categorias = entidadBeneficiariaService.getCategorias();
      e.getFieldErrors().forEach((field, error) -> System.out.println(field + error));
      List<SubcategoriaResponse> subcategorias = entidadBeneficiariaService.getSubcategorias(categoriaId);
      model.addAttribute("categorias", categorias);
      model.addAttribute("categoriaSeleccionadaId", categoriaId);
      model.addAttribute("diasSeleccionados", diasSeleccionados);
      model.addAttribute("mesesSeleccionados", mesesSeleccionados);
      model.addAttribute("aniosSeleccionados", aniosSeleccionados);
      model.addAttribute("cantidadSeleccionada", cantidadSeleccionada);
      model.addAttribute("unidadSeleccionada", unidadSeleccionada);
      model.addAttribute("subcategorias", subcategorias);
      return "entidadBeneficiaria/nuevaNecesidad";
    }
    return "redirect:/entidadBeneficiaria/misNecesidades";
  }
  @GetMapping("/subcategorias")
  @ResponseBody
  public List<SubcategoriaResponse> obtenerSubcategorias(Model model, @RequestParam Long categoriaId) {
    return entidadBeneficiariaService.getSubcategorias(categoriaId);
  }
  @GetMapping("/donacionesEnMovimiento")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') or hasAnyAuthority('VER_DONACIONES_ASIGNADAS')")
  public String donacionesEnMovimiento(Model model, HttpSession session) {
    long id = Long.parseLong(session.getAttribute("idEntidad").toString());
    List<DonacionResponse> donacionesEnTraslado = entidadBeneficiariaService.getDonacionesByIdEntidad(id).stream().filter(d -> d.estado().toString().equals("EN_TRASLADO")).toList();
    model.addAttribute("titulo", "Donaciones en movimiento");
    model.addAttribute("vistaActual", "donacionesEnMovimiento");
    model.addAttribute("donaciones", donacionesEnTraslado);
    return "entidadBeneficiaria/donacionesEnMovimiento";
  }
  @PostMapping("/confirmarRecepcion/{idDonacion}")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') or hasAnyAuthority('CONFIRMAR_RECEPCION_DE_DONACION_ASIGNADA')")
  public String confirmarRecepcion(Model model, HttpSession session, @PathVariable Long idDonacion, HttpServletRequest request){
    long idEntidad = Long.parseLong(session.getAttribute("idEntidad").toString());
    EntidadBeneficiariaDTO entidad = entidadBeneficiariaService.getEntidadById(idEntidad);
    if(entidad.donacionesAsignadas().stream().anyMatch(d-> Objects.equals(d.id(), idDonacion) && d.estado().toString().equals("EN_TRASLADO"))){
      donacionService.confirmarDonacion(idDonacion, "La entidad confirmó la recepción.", "La entidad " + entidad.razonSocial() + ", con id " + entidad.id());
    }
    return "redirect:" + request.getHeader("Referer");
  }
  @GetMapping("/detalleNecesidad/{id}")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') or hasAnyAuthority('VER_MIS_NECESIDADES')")
  public String detalleNecesidad(Model model, HttpSession session, @PathVariable Long id) {
    Long idEntidad =  Long.parseLong(session.getAttribute("idEntidad").toString());

    NecesidadDTO necesidad = entidadBeneficiariaService.getNecesidadById(idEntidad ,id);
    System.out.println(necesidad);
    List<DonacionResponse> donaciones = donacionService.getDonacionesByNecesidad(id);
    model.addAttribute("titulo", "Detalle necesidad");
    model.addAttribute("vistaActual", "detalleNecesidad");
    model.addAttribute("necesidad", necesidad);
    model.addAttribute("periodo", formatearPeriodo(necesidad.periodoRecurrencia()));
    model.addAttribute("donaciones",donaciones);
    return "entidadBeneficiaria/detalleNecesidad";
  }
  public static String formatearPeriodo(Period periodo) {
    if (periodo == null) {
      return "Período no especificado";
    }
    if (periodo.isZero()) {
      return "0 días";
    }

    List<String> partes = new ArrayList<>();

    int anios = periodo.getYears();
    int meses = periodo.getMonths();
    int dias = periodo.getDays();

    if (anios > 0) {
      partes.add(anios + (anios == 1 ? " año" : " años"));
    }
    if (meses > 0) {
      partes.add(meses + (meses == 1 ? " mes" : " meses"));
    }
    if (dias > 0) {
      partes.add(dias + (dias == 1 ? " día" : " días"));
    }

    // Unimos las partes con formato amigable
    if (partes.size() == 1) {
      return partes.get(0);
    } else if (partes.size() == 2) {
      return partes.get(0) + " y " + partes.get(1);
    } else {
      return partes.get(0) + ", " + partes.get(1) + " y " + partes.get(2);
    }
  }
  private void convertirValidationExceptionABindingResult(ValidationException e, BindingResult bindingResult) {
    if(e.hasFieldErrors()) {
      e.getFieldErrors().forEach((field, error) -> bindingResult.rejectValue(field, "error." + field, error));
    }
  }
}
