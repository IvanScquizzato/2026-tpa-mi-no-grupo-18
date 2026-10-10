package ar.edu.utn.frba.dds.front_end_app.controllers;

import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonanteDto;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.RegistroEntidadBeneficiariaForm;
import ar.edu.utn.frba.dds.front_end_app.dto.UsuarioResponseDTO;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.auth.AuthApiService;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.DonanteApiService;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.EntidadBeneficiariaApiService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@RequestMapping("/personaAdministradora")
@Controller
public class PersonaAdministradoraController {
  private static final Logger log = LoggerFactory.getLogger(PersonaAdministradoraController.class);

  private final DonanteApiService donanteApiService;
  private final EntidadBeneficiariaApiService entidadBeneficiariaApiService;
  private final AuthApiService authApiService;

  public PersonaAdministradoraController(DonanteApiService donanteApiService,
                                          EntidadBeneficiariaApiService entidadBeneficiariaApiService,
                                          AuthApiService authApiService) {
    this.donanteApiService = donanteApiService;
    this.entidadBeneficiariaApiService = entidadBeneficiariaApiService;
    this.authApiService = authApiService;
  }

  @GetMapping("/")
  public String home(Model model) {
    return "redirect:/personaAdministradora/gestionDeDonantes";
  }

  @GetMapping("/gestionDeDonantes")
  public String gestionDeDonantes(
        @RequestParam(required = false) String buscar,
        @RequestParam(required = false, defaultValue = "todos") String tipo,
        @RequestParam(required = false, defaultValue = "todos") String estado,
        Model model) {
    List<DonanteDto> donantes = donanteApiService.getAll(buscar, tipo, estado);
    model.addAttribute("donantes", donantes);
    model.addAttribute("paramBuscar", buscar);
    model.addAttribute("paramTipo", tipo);
    model.addAttribute("paramEstado", estado);
    model.addAttribute("totalDonantes", donantes.size());
    model.addAttribute("titulo", "Gestión de donantes");
    model.addAttribute("vistaActual", "gestionDeDonantes");
    return "personaAdministradora/gestionDeDonantes";
  }

  @GetMapping("/registroDeDonaciones")
  public String registroDeDonaciones(Model model) {
    model.addAttribute("titulo", "Registro de donaciones");
    model.addAttribute("vistaActual", "registroDeDonaciones");
    return "personaAdministradora/registroDeDonaciones";
  }

  @GetMapping("/asignacionDeDonaciones")
  public String asignacionDeDonaciones(Model model) {
    model.addAttribute("titulo", "Asignación de donaciones");
    model.addAttribute("vistaActual", "asignacionDeDonaciones");
    return "personaAdministradora/asignacionDeDonaciones";
  }

  @GetMapping("/camiones")
  public String camiones(Model model) {
    model.addAttribute("titulo", "Camiones");
    model.addAttribute("vistaActual", "camiones");
    return "personaAdministradora/camiones";
  }

  @GetMapping("/ranking")
  public String ranking(Model model) {
    model.addAttribute("titulo", "Ranking");
    model.addAttribute("vistaActual", "ranking");
    return "personaAdministradora/ranking";
  }

  @GetMapping("/registrarDonante")
  public String registrarDonante(Model model) {
    model.addAttribute("titulo", "Registrar donante");
    model.addAttribute("vistaActual", "registrarDonante");
    return "personaAdministradora/registrarDonante";
  }

  @GetMapping("/registrarRepresentante")
  public String registrarRepresentante(Model model) {
    model.addAttribute("titulo", "Registrar representante");
    model.addAttribute("vistaActual", "registrarRepresentante");
    return "personaAdministradora/registrarRepresentante";
  }

  @GetMapping("/registrarEntidadBeneficiaria")
  public String registrarEntidadBeneficiaria(Model model) {
    model.addAttribute("titulo", "Registrar entidad beneficiaria");
    model.addAttribute("vistaActual", "registrarEntidadBeneficiaria");
    return "personaAdministradora/registrarEntidadBeneficiaria";
  }

  // TODO: crear también el usuario en autenticacion-service para que la entidad pueda iniciar sesión.
  // Hoy solo se da de alta en donaciones-service.
  @PostMapping("/registrarEntidadBeneficiaria")
  public String procesarRegistroEntidadBeneficiaria(@ModelAttribute RegistroEntidadBeneficiariaForm form,
                                                    Model model,
                                                    RedirectAttributes redirectAttributes) {
    try {
      UsuarioResponseDto usuarioCreado = authApiService.registrar(
        form.username(), form.password(), form.confirmPassword(), form.razonSocial(), "ENTIDAD_BENEFICIARIA"
      );
      EntidadBeneficiariaDTO entidad = entidadBeneficiariaApiService.crear(
        form.toRequest(usuarioCreado != null ? usuarioCreado.id() : null)
      );
      redirectAttributes.addFlashAttribute("exito",
          "La entidad \"" + entidad.razonSocial() + "\" se registró correctamente.");
      return "redirect:/personaAdministradora/registrarEntidadBeneficiaria";
    } catch (Exception e) {
      log.error("Error al registrar entidad beneficiaria: {}", e.getMessage());
      model.addAttribute("titulo", "Registrar entidad beneficiaria");
      model.addAttribute("vistaActual", "registrarEntidadBeneficiaria");
      model.addAttribute("error", "No se pudo registrar la entidad. Intentá nuevamente.");
      model.addAttribute("form", form);
      return "personaAdministradora/registrarEntidadBeneficiaria";
    }
  }

  @PostMapping("/donantes/{id}/baja")
  public String bajaDonante(@PathVariable("id") Long id) {
      donanteApiService.darDeBajaDonante(id);
      return "redirect:/personaAdministradora/gestionDeDonantes";
  }

  @PostMapping("/donantes/{id}/alta")
  public String altaDonante(@PathVariable("id") Long id) {
      donanteApiService.darDeAltaDonante(id);
      return "redirect:/personaAdministradora/gestionDeDonantes";
  }
}