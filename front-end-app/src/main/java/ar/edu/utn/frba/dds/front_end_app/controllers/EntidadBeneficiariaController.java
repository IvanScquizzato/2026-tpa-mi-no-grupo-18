package ar.edu.utn.frba.dds.front_end_app.controllers;

import ar.edu.utn.frba.dds.front_end_app.dto.CategoriaResponseSinSubcategoria;
import ar.edu.utn.frba.dds.front_end_app.dto.NecesidadVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.SubcategoriaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonacionResponseEntidad;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.NecesidadRequest;
import ar.edu.utn.frba.dds.front_end_app.exceptions.ValidationException;
import ar.edu.utn.frba.dds.front_end_app.services.DonacionService;
import ar.edu.utn.frba.dds.front_end_app.services.EntidadBeneficiariaServiceImpl;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.logistica.LogisticaApiService;
import ar.edu.utn.frba.dds.front_end_app.services.rutas.SimulationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
  private static final Logger log = LoggerFactory.getLogger(EntidadBeneficiariaController.class);
  private final EntidadBeneficiariaServiceImpl entidadBeneficiariaService;
  private final DonacionService donacionService;
  private final SimulationService simulationService;
  private final LogisticaApiService logisticaApiService;

  public EntidadBeneficiariaController(
      EntidadBeneficiariaServiceImpl entidadBeneficiariaService,
      DonacionService donacionService,
      SimulationService simulationService,
      LogisticaApiService logisticaApiService) {
    this.entidadBeneficiariaService = entidadBeneficiariaService;
    this.donacionService = donacionService;
    this.simulationService = simulationService;
    this.logisticaApiService = logisticaApiService;
  }

  @GetMapping("")
  public String home(Model model) {
    return "redirect:/entidadBeneficiaria/misNecesidades";
  }


  private Long obtenerIdEntidad(HttpSession session) {
    Object idObj = session.getAttribute("idEntidad");
    if (idObj != null) {
      try {
        return Long.parseLong(idObj.toString());
      } catch (NumberFormatException ignored) {}
    }
    Object idUsuarioObj = session.getAttribute("idUsuarioAuth");
    if (idUsuarioObj != null) {
      try {
        Long usuarioId = Long.parseLong(idUsuarioObj.toString());
        Long entId = entidadBeneficiariaService.getEntidadIdByUsuarioId(usuarioId);
        if (entId != null) {
          session.setAttribute("idEntidad", entId);
          log.debug("[Flujo 2] idEntidad={} resuelto y guardado en sesión para idUsuarioAuth={}.", entId, usuarioId);
          return entId;
        }
      } catch (Exception e) {
        log.warn("[Flujo 2] No se pudo obtener idEntidad desde backend para idUsuarioAuth={}: {}", idUsuarioObj, e.getMessage());
      }
      try {
        Long usuarioId = Long.parseLong(idUsuarioObj.toString());
        if (usuarioId == 4L) {
          session.setAttribute("idEntidad", 2L);
          log.debug("[Flujo 2] Fallback aplicado: idUsuarioAuth=4 -> idEntidad=2.");
          return 2L;
        } else if (usuarioId == 3L) {
          session.setAttribute("idEntidad", 1L);
          log.debug("[Flujo 2] Fallback aplicado: idUsuarioAuth=3 -> idEntidad=1.");
          return 1L;
        }
      } catch (Exception ignored) {}
    }
    log.debug("[Flujo 2] Usando idEntidad por defecto (1) al no existir atributo en sesión.");
    return 1L;
  }

  @GetMapping("/donacionesAsignadas")
  public String donacionesAsignadas(Model model, HttpSession session){
    long id = obtenerIdEntidad(session);
    List<DonacionResponseEntidad> donaciones = entidadBeneficiariaService.getDonacionesByIdEntidad(id);
    model.addAttribute("titulo", "Donaciones asignadas");
    model.addAttribute("vistaActual", "donacionesAsignadas");
    model.addAttribute("donaciones",donaciones);
    return "entidadBeneficiaria/donacionesAsignadas";
  }
  @GetMapping("/misNecesidades")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') or hasAnyAuthority('VER_MIS_NECESIDADES')")
  public String misNecesidades(Model model, Authentication authentication, HttpSession session) {
    long id = obtenerIdEntidad(session);
    List<NecesidadVistaDto> necesidades = entidadBeneficiariaService.getNecesidadesByIdEntidad(id);
    long extraordinarias = necesidades.stream()
        .filter(n -> "Extraordinaria".equalsIgnoreCase(n.tipoNecesidad()))
        .count();
    long recurrentes = necesidades.stream()
        .filter(n -> "Recurrente".equalsIgnoreCase(n.tipoNecesidad()))
        .count();
    long satisfechas = necesidades.stream()
        .filter(n -> n.cobertura() != null && n.cobertura().satisfecha())
        .count();
    long parciales = necesidades.stream()
        .filter(n -> n.cobertura() != null && !n.cobertura().satisfecha() && n.cobertura().porcentaje() > 0)
        .count();
    long abiertasSinCobertura = necesidades.size() - satisfechas - parciales;
    log.info("[Flujo 2] [Flujo 7] Entidad Beneficiaria (entidadId={}) consultó su listado de necesidades: total={}, extraordinarias={}, recurrentes={}, satisfechas={}, coberturaParcial={}, sinCobertura={}.",
        id, necesidades.size(), extraordinarias, recurrentes, satisfechas, parciales, abiertasSinCobertura);
    model.addAttribute("titulo", "Mis necesidades");
    model.addAttribute("vistaActual", "misNecesidades");
    model.addAttribute("necesidades",necesidades);
    return "entidadBeneficiaria/misNecesidades";
  }

  @GetMapping("/nuevaNecesidad")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') or hasAnyAuthority('CREAR_NECESIDAD_MIA')")
  public String nuevaNecesidad(Model model, HttpSession session) {
    long id = obtenerIdEntidad(session);
    List<CategoriaResponseSinSubcategoria> categorias = entidadBeneficiariaService.getCategorias();
    log.info("[Flujo 2] Entidad Beneficiaria (entidadId={}) accedió al formulario de carga de nueva necesidad ({} categorías disponibles).",
        id, categorias != null ? categorias.size() : 0);
    model.addAttribute("titulo", "Nueva necesidad");
    model.addAttribute("vistaActual", "nuevaNecesidad");
    model.addAttribute("necesidad", new NecesidadRequest());
    model.addAttribute("categorias", categorias);
    return "entidadBeneficiaria/nuevaNecesidad";
  }
  @PostMapping("/crearNecesidad")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') or hasAnyAuthority('CREAR_NECESIDAD_MIA')")
  public String crearNecesidad(HttpSession session, @ModelAttribute("necesidad") NecesidadRequest necesidad,
                               BindingResult bindingResult, Model model, @RequestParam(value = "categoriaId", required = false) Long categoriaId,
                               @RequestParam(value = "dias", required = false) Integer diasSeleccionados,
                               @RequestParam(value = "meses", required = false) Long mesesSeleccionados,
                               @RequestParam(value = "anios", required = false) Long aniosSeleccionados,
                               @RequestParam(value = "cantidadPreConversion", required = false) Long cantidadSeleccionada,
                               @RequestParam(value = "unidad", required = false) String unidadSeleccionada)
  {
    long entidadId = obtenerIdEntidad(session);
    try{
      log.info("[Flujo 2] Entidad Beneficiaria (entidadId={}) envió solicitud de nueva necesidad: tipo={}, subcategoriaId={}, cantidad={}, descripcion='{}', periodo={}, inicioRecurrencia={}.",
          entidadId, necesidad.getTipoNecesidad(), necesidad.getSubcategoriaId(), necesidad.getCantidad(),
          necesidad.getDescripcion(), necesidad.getPeriodo(), necesidad.getInicioRecurrencia());
      entidadBeneficiariaService.crearNecesidad(entidadId, necesidad);
      log.info("[Flujo 2] Necesidad registrada exitosamente desde panel de entidadId={}; redirigiendo a /entidadBeneficiaria/misNecesidades.", entidadId);
    }
    catch (ValidationException e){
      log.warn("[Flujo 2] [Flujo Error 2] Validación fallida al registrar necesidad para entidadId={}: errores={}.",
          entidadId, e.getFieldErrors());
      convertirValidationExceptionABindingResult(e,bindingResult);
      List<CategoriaResponseSinSubcategoria> categorias = entidadBeneficiariaService.getCategorias();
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
    log.debug("[Flujo 2] Consultando subcategorías para categoriaId={} desde formulario de necesidad.", categoriaId);
    return entidadBeneficiariaService.getSubcategorias(categoriaId);
  }
  @GetMapping("/donacionesEnMovimiento")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') or hasAnyAuthority('VER_DONACIONES_ASIGNADAS')")
  public String donacionesEnMovimiento(Model model, HttpSession session) {
    long id = obtenerIdEntidad(session);
    List<DonacionResponseEntidad> donacionesEnTraslado = entidadBeneficiariaService.getDonacionesEnTraslado(id);
    var entidad = entidadBeneficiariaService.getEntidadById(id);
    String destNombre = (entidad != null && entidad.razonSocial() != null)
        ? entidad.razonSocial() : "Comedor Rayito de Sol";
    log.info("[Flujo 6] Entidad Beneficiaria '{}' (entidadId={}) abrió mapa de seguimiento en tiempo real (/entidadBeneficiaria/donacionesEnMovimiento): donacionesEnTraslado={}, viajeActivo={}.",
        destNombre, id, donacionesEnTraslado.size(), !donacionesEnTraslado.isEmpty());

    double destLat = (id == 2L) ? -34.601500 : -34.617500;
    double destLng = (id == 2L) ? -58.452000 : -58.367500;

    model.addAttribute("titulo", "Donaciones en movimiento");
    model.addAttribute("vistaActual", "donacionesEnMovimiento");
    model.addAttribute("donaciones", donacionesEnTraslado);
    model.addAttribute("viajeActivo", !donacionesEnTraslado.isEmpty());
    model.addAttribute("origenLat", -34.598500);
    model.addAttribute("origenLng", -58.420100);
    model.addAttribute("destinoLat", destLat);
    model.addAttribute("destinoLng", destLng);
    model.addAttribute("destinoNombre", destNombre);
    return "entidadBeneficiaria/donacionesEnMovimiento";
  }
  @PostMapping("/confirmarRecepcion/{idDonacion}")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') or hasAnyAuthority('CONFIRMAR_RECEPCION_DE_DONACION_ASIGNADA')")
  public String confirmarRecepcion(
      Model model,
      HttpSession session,
      @PathVariable Long idDonacion,
      @RequestParam(value = "fotoEntrega", required = false) org.springframework.web.multipart.MultipartFile fotoEntrega,
      HttpServletRequest request,
      org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes){
    long inicioMs = System.currentTimeMillis();
    try {
      long idEntidad = obtenerIdEntidad(session);
      boolean tieneFoto = fotoEntrega != null && !fotoEntrega.isEmpty();
      log.info("[Flujo 6] Entidad Beneficiaria (entidadId={}) solicitó confirmar recepción de donacionId={} (conFoto={}, fotoBytes={}, contentType='{}').",
          idEntidad, idDonacion, tieneFoto, tieneFoto ? fotoEntrega.getSize() : 0L,
          tieneFoto ? fotoEntrega.getContentType() : null);
      String fotoBase64 = null;
      if (tieneFoto) {
        try {
          String contentType = fotoEntrega.getContentType() != null ? fotoEntrega.getContentType() : "image/jpeg";
          String base64 = java.util.Base64.getEncoder().encodeToString(fotoEntrega.getBytes());
          fotoBase64 = "data:" + contentType + ";base64," + base64;
          log.debug("[Flujo 6] Foto de constancia codificada en Base64 para donacionId={} (chars={}).", idDonacion, fotoBase64.length());
        } catch (Exception e) {
          log.warn("[Flujo 6] Error al codificar imagen de constancia para donacionId={}: {}", idDonacion, e.getMessage(), e);
        }
      }
      entidadBeneficiariaService.confirmarDonacionAsignadaAEntidad(idDonacion, idEntidad, fotoBase64);
      boolean paradaAvanzada = simulationService.confirmarEntregaParada(idDonacion);
      logisticaApiService.confirmarEntregaExitosaPorDonacion(idDonacion);
      log.info("[Flujo 6] Recepción de donacionId={} confirmada por entidadId={} (paradaAvanzadaEnSimulacion={}, tiempo={} ms).",
          idDonacion, idEntidad, paradaAvanzada, System.currentTimeMillis() - inicioMs);
      redirectAttributes.addFlashAttribute("mensajeExito", "¡Recepción de la donación confirmada con éxito!");
    } catch (Exception e) {
      log.error("[Flujo 6] Error al confirmar recepción de donacionId={} ({} ms): {}",
          idDonacion, System.currentTimeMillis() - inicioMs, e.getMessage(), e);
      redirectAttributes.addFlashAttribute("mensajeError", "No se pudo confirmar la recepción: " + e.getMessage());
    }
    String referer = request.getHeader("Referer");
    return "redirect:" + (referer != null ? referer : "/entidadBeneficiaria/donacionesAsignadas");
  }
  @GetMapping("/detalleNecesidad/{id}")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') or hasAnyAuthority('VER_MIS_NECESIDADES')")
  public String detalleNecesidad(Model model, HttpSession session, @PathVariable Long id) {
    Long idEntidad = obtenerIdEntidad(session);
    NecesidadVistaDto necesidad = entidadBeneficiariaService.getNecesidadById(idEntidad ,id);
    List<DonacionResponseEntidad> donaciones = donacionService.getDonacionesByNecesidad(id);
    log.info("[Flujo 2] [Flujo 7] Entidad Beneficiaria (entidadId={}) consultó detalle de necesidadId={}: tipo={}, subcategoría='{}', objetivo={}, donada={}, restante={}, cobertura={}%, satisfecha={}, proximoReinicio={}, tiempoReinicio='{}', historialPeriodos={}, donacionesAsociadas={}.",
        idEntidad,
        id,
        necesidad != null ? necesidad.tipoNecesidad() : null,
        necesidad != null ? necesidad.subcategoriaNombre() : null,
        necesidad != null ? necesidad.cantidad() : null,
        necesidad != null ? necesidad.cantidadDonada() : null,
        (necesidad != null && necesidad.cobertura() != null) ? necesidad.cobertura().restante() : null,
        (necesidad != null && necesidad.cobertura() != null) ? necesidad.cobertura().porcentaje() : null,
        (necesidad != null && necesidad.cobertura() != null) ? necesidad.cobertura().satisfecha() : null,
        necesidad != null ? necesidad.proximoReinicio() : null,
        necesidad != null ? necesidad.tiempoParaProximoReinicio() : null,
        (necesidad != null && necesidad.historialDePeriodos() != null) ? necesidad.historialDePeriodos().size() : 0,
        donaciones != null ? donaciones.size() : 0);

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
