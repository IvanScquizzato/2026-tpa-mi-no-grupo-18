package ar.edu.utn.frba.dds.front_end_app.controllers;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.common.messaging.NotificationResponseDto;
import ar.edu.utn.frba.dds.front_end_app.dto.CategoriaResponseSinSubcategoria;
import ar.edu.utn.frba.dds.front_end_app.dto.SubcategoriaRequest;
import ar.edu.utn.frba.dds.front_end_app.dto.SubcategoriaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.UsuarioResponseDTO;
import ar.edu.utn.frba.dds.front_end_app.dto.admin.DonacionConPesaje;
import ar.edu.utn.frba.dds.front_end_app.dto.admin.PesajeResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonacionResponseEntidad;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonanteDto;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.PaginaDonantesDto;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.RegistroDonanteAdminForm;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.SugerenciaMatchResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.RegistroEntidadBeneficiariaForm;
import ar.edu.utn.frba.dds.front_end_app.dto.logistica.CamionRequest;
import ar.edu.utn.frba.dds.front_end_app.dto.logistica.CamionResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.ranking.DonanteRankingItemDto;
import ar.edu.utn.frba.dds.front_end_app.dto.ranking.RankingResponseDto;
import ar.edu.utn.frba.dds.front_end_app.exceptions.BackendNoDisponibleException;
import ar.edu.utn.frba.dds.front_end_app.exceptions.UnauthorizedException;
import ar.edu.utn.frba.dds.front_end_app.exceptions.ValidationException;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.auth.AuthApiService;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.DonacionApiService;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.DonanteApiService;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.EntidadBeneficiariaApiService;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.incentivos.IncentivosApiService;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.logistica.LogisticaApiService;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.notificaciones.NotificacionesApiService;
import ar.edu.utn.frba.dds.front_end_app.services.internal.AlmacenamientoFotosService;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@RequestMapping("/personaAdministradora")
@Controller
public class PersonaAdministradoraController {
  private static final Logger log = LoggerFactory.getLogger(PersonaAdministradoraController.class);

  private final DonanteApiService donanteApiService;
  private final LogisticaApiService logisticaApiService;
  private final IncentivosApiService incentivosApiService;
  private final EntidadBeneficiariaApiService entidadBeneficiariaApiService;
  private final AuthApiService authApiService;
  private final DonacionApiService donacionApiService;
  private final AlmacenamientoFotosService almacenamientoFotosService;
  private final NotificacionesApiService notificacionesApiService;

  public PersonaAdministradoraController(
      DonanteApiService donanteApiService,
      LogisticaApiService logisticaApiService,
      IncentivosApiService incentivosApiService,
      EntidadBeneficiariaApiService entidadBeneficiariaApiService,
      AuthApiService authApiService,
      DonacionApiService donacionApiService,
      AlmacenamientoFotosService almacenamientoFotosService,
      NotificacionesApiService notificacionesApiService) {
    this.donanteApiService = donanteApiService;
    this.logisticaApiService = logisticaApiService;
    this.incentivosApiService = incentivosApiService;
    this.entidadBeneficiariaApiService = entidadBeneficiariaApiService;
    this.authApiService = authApiService;
    this.donacionApiService = donacionApiService;
    this.almacenamientoFotosService = almacenamientoFotosService;
    this.notificacionesApiService = notificacionesApiService;
  }

  @GetMapping("/")
  public String home(Model model) {
    return "redirect:/personaAdministradora/gestionDeDonantes";
  }

  @GetMapping("/gestionDeDonantes")
  @PreAuthorize("hasAuthority('VER_DONANTES')")
  public String gestionDeDonantes(
      @RequestParam(required = false) String buscar,
      @RequestParam(required = false, defaultValue = "todos") String tipo,
      @RequestParam(required = false, defaultValue = "todos") String estado,
      @RequestParam(required = false, defaultValue = "1") int pagina,
      Model model,
      Authentication auth) {
    if(Objects.equals(estado, "baja")){
      if(auth.getAuthorities().stream()
          .noneMatch(a -> Objects.equals(a.getAuthority(), "VER_DONANTES_INACTIVOS"))){
        log.warn("[Flujo Error 1] [Security] Usuario '{}' intentó consultar donantes inactivos sin permiso VER_DONANTES_INACTIVOS.",
            auth.getName());
        throw new UnauthorizedException("No tiene permiso para ver donantes inactivos");
      }
    }
    int tamanoPagina = 20;
    int paginaSolicitada = Math.max(1, pagina);
    PaginaDonantesDto paginaDto = donanteApiService.getPaginados(buscar, tipo, estado, paginaSolicitada, tamanoPagina);

    int totalDonantes = (int) paginaDto.totalElements();
    int totalPaginas = Math.max(1, paginaDto.totalPages());
    int paginaActual = Math.max(1, Math.min(paginaSolicitada, totalPaginas));

    if (paginaActual != paginaSolicitada && totalDonantes > 0) {
      paginaDto = donanteApiService.getPaginados(buscar, tipo, estado, paginaActual, tamanoPagina);
    }

    List<DonanteDto> donantesPaginados = paginaDto.content() != null ? paginaDto.content() : List.of();
    int indiceInicio = (paginaActual - 1) * tamanoPagina;
    int indiceFin = Math.min(indiceInicio + donantesPaginados.size(), totalDonantes);

    int registroDesde = totalDonantes > 0 ? (indiceInicio + 1) : 0;
    int registroHasta = indiceFin;

    model.addAttribute("donantes", donantesPaginados);
    model.addAttribute("paramBuscar", buscar);
    model.addAttribute("paramTipo", tipo);
    model.addAttribute("paramEstado", estado);
    model.addAttribute("paginaActual", paginaActual);
    model.addAttribute("totalPaginas", totalPaginas);
    model.addAttribute("totalDonantes", totalDonantes);
    model.addAttribute("registroDesde", registroDesde);
    model.addAttribute("registroHasta", registroHasta);
    model.addAttribute("titulo", "Gestión de donantes");
    model.addAttribute("vistaActual", "gestionDeDonantes");
    return "personaAdministradora/gestionDeDonantes";
  }

  @GetMapping("/registroDeDonaciones")
  @PreAuthorize("hasAuthority('VER_DONANTES') and hasAuthority('REGISTRAR_DONANTE')")
  public String registroDeDonaciones(Model model) {
    List<SubcategoriaResponse> subcategorias = donacionApiService.obtenerSubcategorias();
    List<CategoriaResponseSinSubcategoria> categorias = donacionApiService.obtenerCategorias();
    log.info("[Flujo 3] Acceso al formulario de registro de donaciones en depósito. Catálogo cargado: {} categorías, {} subcategorías.",
        categorias.size(), subcategorias.size());
    model.addAttribute("donantes", List.of());
    model.addAttribute("subcategorias", subcategorias);
    model.addAttribute("categorias", categorias);
    model.addAttribute("titulo", "Registro de donaciones");
    model.addAttribute("vistaActual", "registroDeDonaciones");
    return "personaAdministradora/registroDeDonaciones";
  }

  @GetMapping("/donantes/buscar")
  @ResponseBody
  @PreAuthorize("hasAuthority('VER_DONANTES')")
  public List<DonanteDto> buscarDonantesParaRegistro(@RequestParam(name = "q", required = false) String query) {
    if (query == null || query.isBlank()) {
      return List.of();
    }
    return donanteApiService.getPaginados(query.trim(), null, null, 1, 10).content();
  }

  @PostMapping("/subcategorias")
  @ResponseBody
  @PreAuthorize("hasAuthority('CREAR_SUBCATEGORIAS')")
  public ResponseEntity<?> crearSubcategoria(@RequestBody SubcategoriaRequest request) {
    try {
      SubcategoriaResponse sub = donacionApiService.crearSubcategoria(request);
      return ResponseEntity.ok(sub);
    } catch (Exception e) {
      log.error("Error al crear subcategoría: {}", e.getMessage());
      return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage() != null ? e.getMessage() : "Error al crear subcategoría"));
    }
  }

  @PostMapping("/fotos")
  @ResponseBody
  @PreAuthorize("hasAuthority('REGISTRAR_DONANTE')")
  public ResponseEntity<?> subirFotoDeBien(@RequestParam("archivo") MultipartFile archivo) {
    log.info("[Flujo 3] Solicitud POST /personaAdministradora/fotos recibida: archivo='{}', contentType='{}', tamaño={} bytes.",
        archivo != null ? archivo.getOriginalFilename() : "null",
        archivo != null ? archivo.getContentType() : "null",
        archivo != null ? archivo.getSize() : 0);
    try {
      String url = almacenamientoFotosService.guardar(archivo);
      log.info("[Flujo 3] Foto de bien guardada exitosamente en '{}'.", url);
      return ResponseEntity.ok(java.util.Map.of("url", url));
    } catch (IllegalArgumentException e) {
      log.warn("[Flujo 3] [Flujo Error 2] Foto de bien rechazada: {}", e.getMessage());
      return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
    } catch (Exception e) {
      log.error("[Flujo 3] Error inesperado al guardar la foto del bien: {}", e.getMessage(), e);
      return ResponseEntity.internalServerError().body(java.util.Map.of("error", "No se pudo guardar la imagen."));
    }
  }

  @PostMapping("/registroDeDonaciones")
  @PreAuthorize("hasAuthority('REGISTRAR_DONACION')")
  public String registrarDonacionEnDeposito(
      @RequestParam Long idDonante,
      @RequestParam(required = false) String fechaDonacion,
      @RequestParam(required = false) String descripcionDonacion,
      @RequestParam(required = false) String bienesJson,
      @RequestParam(required = false) String nombreItem,
      @RequestParam(required = false) Double cantidadItem,
      @RequestParam(required = false) String estadoItem,
      RedirectAttributes redirectAttributes) {
    long inicioMs = System.currentTimeMillis();
    boolean modoJson = bienesJson != null && !bienesJson.isBlank();
    log.info("[Flujo 3] Inicio de registro de donación en depósito desde front-end-app: idDonante={}, modo={}, descripción='{}'.",
        idDonante, modoJson ? "lote-json" : "item-simple", descripcionDonacion);
    try {
      if (modoJson) {
        donacionApiService.registrarDonacionEnDeposito(idDonante, descripcionDonacion, bienesJson);
      } else {
        donacionApiService.registrarDonacionEnDeposito(idDonante, descripcionDonacion, nombreItem, cantidadItem, estadoItem);
      }
      log.info("[Flujo 3] Donación registrada en depósito correctamente para idDonante={} en {} ms. Redirigiendo a asignación de donaciones.",
          idDonante, System.currentTimeMillis() - inicioMs);
      redirectAttributes.addFlashAttribute("exito", "Donación registrada en depósito con éxito.");
      return "redirect:/personaAdministradora/asignacionDeDonaciones";
    }
    catch(ValidationException e){
      log.warn("[Flujo 3] [Flujo Error 2] Validación fallida al registrar donación para idDonante={}: {}", idDonante, e.getFieldErrors());
      preservarEstadoFormularioDonacion(idDonante, fechaDonacion, descripcionDonacion, bienesJson, e.getFieldErrors(), redirectAttributes);
      redirectAttributes.addFlashAttribute("error", formatearErrores(e.getFieldErrors()));
      return "redirect:/personaAdministradora/registroDeDonaciones";
    }
    catch (BackendNoDisponibleException e) {
      throw e;
    }
    catch (Exception e) {
      log.error("[Flujo 3] Error al registrar donación en depósito para idDonante={}: {}", idDonante, e.getMessage(), e);
      preservarEstadoFormularioDonacion(idDonante, fechaDonacion, descripcionDonacion, bienesJson, null, redirectAttributes);
      redirectAttributes.addFlashAttribute("error", "No se pudo registrar la donación: " + e.getMessage());
      return "redirect:/personaAdministradora/registroDeDonaciones";
    }
  }

  private void preservarEstadoFormularioDonacion(
      Long idDonante,
      String fechaDonacion,
      String descripcionDonacion,
      String bienesJson,
      Map<String, String> fieldErrors,
      RedirectAttributes redirectAttributes) {
    redirectAttributes.addFlashAttribute("idDonantePreseleccionado", idDonante);
    redirectAttributes.addFlashAttribute("fechaDonacionPrevia", fechaDonacion);
    redirectAttributes.addFlashAttribute("descripcionDonacionPrevia", descripcionDonacion);
    if (idDonante != null) {
      try {
        DonanteDto donante = donanteApiService.obtenerPorId(idDonante);
        if (donante != null) {
          redirectAttributes.addFlashAttribute("donantePreseleccionado", donante);
        }
      } catch (Exception ignored) {
      }
    }
    if (bienesJson != null && !bienesJson.isBlank()) {
      String jsonConservar = bienesJson;
      if (fieldErrors != null && !fieldErrors.isEmpty()) {
        try {
          tools.jackson.databind.ObjectMapper mapper = new tools.jackson.databind.ObjectMapper();
          List<Map<String, Object>> lista = mapper.readValue(
              bienesJson,
              new tools.jackson.core.type.TypeReference<List<Map<String, Object>>>() {});
          List<Map<String, Object>> validos = lista.stream()
              .filter(item -> {
                Object nombreObj = item.get("nombre");
                String clave = (nombreObj != null ? nombreObj.toString() : "Bien sin nombre") + ": ";
                return !fieldErrors.containsKey(clave);
              })
              .toList();
          jsonConservar = mapper.writeValueAsString(validos);
        } catch (Exception ignored) {
        }
      }
      redirectAttributes.addFlashAttribute("bienesJsonPrevio", jsonConservar);
    }
  }

  @GetMapping("/asignacionDeDonaciones")
  @PreAuthorize("hasAuthority('VER_TODAS_LAS_DONACIONES') and hasAuthority('VER_MATCHEOS')")
  public String asignacionDeDonaciones(
      @RequestParam(required = false) String estado,
      @RequestParam(required = false) String buscar,
      Model model) {
    List<DonacionResponseEntidad> donaciones = donacionApiService.obtenerTodasLasDonaciones();
    List<SugerenciaMatchResponse> matcheos = donacionApiService.obtenerSugerenciasDeMatcheo();

    if (estado != null && !estado.isBlank() && !estado.equalsIgnoreCase("todos")) {
      donaciones = donaciones.stream()
          .filter(d -> d.estado() != null && d.estado().name().equalsIgnoreCase(estado))
          .toList();
    }
    if (buscar != null && !buscar.isBlank()) {
      String b = buscar.trim().toLowerCase();
      donaciones = donaciones.stream()
          .filter(d -> (d.id() != null && d.id().toString().contains(b)) ||
                       (d.descripcionGeneral() != null && d.descripcionGeneral().toLowerCase().contains(b)))
          .toList();
    }
    List<PesajeResponse> pesajes = logisticaApiService.getPesajes(donaciones.stream().map(DonacionResponseEntidad::id).toList());
    List<DonacionConPesaje> donacionConPesajes = donaciones.stream().map(d ->
        new DonacionConPesaje(
            d.id(),
            d.bienes(),
            d.cantidadDonada(),
            d.descripcionGeneral(),
            d.estado(),
            d.ultimaActualizacion(),
            d.subcategoria(),
            d.NecesidadAsignadaId(),
            d.PeriodoAsignadoId(),
            d.fotoEntrega(),
            d.nombreEntidad(),
            pesajes.stream().filter(p-> Objects.equals(p.idDonacion(), d.id())).findFirst().orElse(null))).toList();
    model.addAttribute("donaciones", donacionConPesajes);
    model.addAttribute("matcheos", matcheos);
    model.addAttribute("paramEstado", estado);
    model.addAttribute("paramBuscar", buscar);
    model.addAttribute("totalDonaciones", donaciones.size());
    model.addAttribute("titulo", "Asignación de donaciones");
    model.addAttribute("vistaActual", "asignacionDeDonaciones");
    log.info("[Flujo 4] Acceso al panel de asignación y matchmaking (filtroEstado={}, filtroBuscar={}): {} donaciones mostradas, {} sugerencias de matcheo.",
        estado, buscar, donaciones.size(), matcheos.size());
    return "personaAdministradora/asignacionDeDonaciones";
  }

  @PostMapping("/donaciones/{id}/vencer")
  @PreAuthorize("hasAuthority('CAMBIAR_ESTADO_DONACION')")
  public String vencerDonacion(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
    try {
      log.info("[Flujo Error 2] Marcando donacionId={} como VENCIDA desde panel administrador.", id);
      donacionApiService.marcarComoVencida(id);
      redirectAttributes.addFlashAttribute("exito", "Donación #" + id + " marcada como vencida.");
    } catch (BackendNoDisponibleException e) {
      throw e;
    } catch (Exception e) {
      log.error("[Flujo Error 2] Error al marcar donacionId={} como vencida: {}", id, e.getMessage(), e);
      redirectAttributes.addFlashAttribute("error", "No se pudo marcar la donación como vencida: " + e.getMessage());
    }
    return "redirect:/personaAdministradora/asignacionDeDonaciones";
  }

  @PostMapping("/donaciones/{id}/reingresar")
  @PreAuthorize("hasAuthority('CAMBIAR_ESTADO_DONACION')")
  public String reingresarDonacionAlDeposito(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
    long inicioMs = System.currentTimeMillis();
    log.info("[Flujo Error 3] Administrador solicitando reingreso al depósito para donacionId={} (tras entrega fallida).", id);
    try {
      donacionApiService.reingresarAlDeposito(id);
      log.info("[Flujo Error 3] DonacionId={} reingresada al depósito correctamente en {} ms; disponible para replanificación.",
          id, System.currentTimeMillis() - inicioMs);
      redirectAttributes.addFlashAttribute("exito", "Donación #" + id + " reingresada al depósito con éxito y disponible para ser asignada nuevamente.");
    } catch (BackendNoDisponibleException e) {
      throw e;
    } catch (Exception e) {
      log.error("[Flujo Error 3] Error al reingresar donacionId={} al depósito ({} ms): {}",
          id, System.currentTimeMillis() - inicioMs, e.getMessage(), e);
      redirectAttributes.addFlashAttribute("error", "No se pudo reingresar la donación al depósito: " + e.getMessage());
    }
    return "redirect:/personaAdministradora/asignacionDeDonaciones";
  }

  @PostMapping("/donaciones/{id}/pesaje")
  @PreAuthorize("hasAnyAuthority('CAMBIAR_ESTADO_DONACION', 'VER_TODAS_LAS_DONACIONES')")
  public String registrarPesaje(
      @PathVariable("id") Long id,
      @RequestParam("peso") Double peso,
      @RequestParam("volumen") Double volumen,
      RedirectAttributes redirectAttributes) {
    long inicioMs = System.currentTimeMillis();
    log.info("[Flujo 5] Solicitud de registro de pesaje desde front-end-app: donacionId={}, peso={} kg, volumen={} m³.",
        id, peso, volumen);
    try {
      // Regla de negocio: La donación debe estar asignada previamente a una entidad
      List<DonacionResponseEntidad> todas = donacionApiService.obtenerTodasLasDonaciones();
      DonacionResponseEntidad donacion = todas.stream()
          .filter(d -> Objects.equals(d.id(), id))
          .findFirst().orElse(null);
      if (donacion != null && donacion.estado() != null && "DEPOSITO".equalsIgnoreCase(donacion.estado().name())) {
        log.warn("[Flujo 5] Pesaje rechazado para donacionId={}: la donación aún está en estado DEPOSITO y no fue asignada.", id);
        redirectAttributes.addFlashAttribute("error", "No se puede registrar el pesaje de la Donación #" + id + " porque aún está en depósito. Primero debe asignarse a una entidad beneficiaria.");
        return "redirect:/personaAdministradora/asignacionDeDonaciones";
      }

      logisticaApiService.registrarPesaje(id, peso, volumen);
      log.info("[Flujo 5] Pesaje registrado correctamente desde front-end-app para donacionId={} en {} ms. Lista para planificación.",
          id, System.currentTimeMillis() - inicioMs);
      redirectAttributes.addFlashAttribute("exito", "Pesaje registrado con éxito para la Donación #" + id + " (" + peso + " kg, " + volumen + " m³). Donación lista para planificar ruta.");
    } catch (BackendNoDisponibleException e) {
      throw e;
    } catch (Exception e) {
      log.error("[Flujo 5] Error al registrar pesaje para la donación #{}: {}", id, e.getMessage(), e);
      redirectAttributes.addFlashAttribute("error", "No se pudo registrar el pesaje: " + e.getMessage());
    }
    return "redirect:/personaAdministradora/asignacionDeDonaciones";
  }

  @PostMapping("/matcheos/ejecutar")
  @PreAuthorize("hasAnyAuthority('VER_MATCHEOS', 'SELECCIONAR_MATCHEO')")
  public String ejecutarMatcheoADemanda(RedirectAttributes redirectAttributes) {
    long inicioMs = System.currentTimeMillis();
    log.info("[Flujo 4] Disparo manual de matchmaking a demanda solicitado desde front-end-app.");
    try {
      donacionApiService.ejecutarMatcheo();
      log.info("[Flujo 4] Matchmaking a demanda completado desde front-end-app en {} ms.",
          System.currentTimeMillis() - inicioMs);
      redirectAttributes.addFlashAttribute("exito", "Matchmaking ejecutado a demanda con éxito. Se actualizaron las sugerencias de Compatibilidad Semántica y Prioridad Sub-atendidos.");
    } catch (BackendNoDisponibleException e) {
      throw e;
    } catch (Exception e) {
      log.error("[Flujo 4] Error al ejecutar matchmaking a demanda: {}", e.getMessage(), e);
      redirectAttributes.addFlashAttribute("error", "No se pudo ejecutar el matchmaking: " + e.getMessage());
    }
    return "redirect:/personaAdministradora/asignacionDeDonaciones";
  }

  @PostMapping({"/matcheos/{idMatcheo}/asignar", "/matcheos/{idMatcheo}/asignar/{idNecesidadPath}"})
  @PreAuthorize("hasAuthority('SELECCIONAR_MATCHEO')")
  public String asignarMatcheo(
      @PathVariable("idMatcheo") Long idMatcheo,
      @PathVariable(value = "idNecesidadPath", required = false) String idNecesidadPath,
      @RequestParam(value = "idNecesidad", required = false) Long idNecesidadParam,
      RedirectAttributes redirectAttributes) {
    long inicioMs = System.currentTimeMillis();
    try {
      Long idNecesidad = idNecesidadParam;
      if (idNecesidad == null && idNecesidadPath != null) {
        idNecesidad = Long.parseLong(idNecesidadPath);
      }
      log.info("[Flujo 4] Confirmación manual de asignación solicitada desde front-end-app: idMatcheo={}, idNecesidad={}.",
          idMatcheo, idNecesidad);
      donacionApiService.seleccionarMatcheo(idMatcheo, idNecesidad);
      log.info("[Flujo 4] Asignación confirmada desde front-end-app: idMatcheo={}, idNecesidad={} en {} ms.",
          idMatcheo, idNecesidad, System.currentTimeMillis() - inicioMs);
      redirectAttributes.addFlashAttribute("exito", "Donación asignada correctamente a la entidad beneficiaria.");
    } catch (BackendNoDisponibleException e) {
      throw e;
    } catch (Exception e) {
      log.error("[Flujo 4] Error al asignar matcheo idMatcheo={}: {}", idMatcheo, e.getMessage(), e);
      redirectAttributes.addFlashAttribute("error", "No se pudo asignar la donación: " + e.getMessage());
    }
    return "redirect:/personaAdministradora/asignacionDeDonaciones";
  }

  @GetMapping("/camiones")
  @PreAuthorize("hasAuthority('GESTIONAR_CAMIONES')")
  public String camiones(Model model) {
    List<CamionResponse> camiones = logisticaApiService.obtenerTodosLosCamionesConDonaciones();
    model.addAttribute("camiones", camiones);
    model.addAttribute("totalCamiones", camiones.size());
    model.addAttribute("titulo", "Camiones");
    model.addAttribute("vistaActual", "camiones");
    return "personaAdministradora/camiones";
  }

  @PostMapping("/camiones")
  @PreAuthorize("hasAuthority('GESTIONAR_CAMIONES')")
  public String agregarCamion(CamionRequest request, RedirectAttributes redirectAttributes) {
      try {
          logisticaApiService.agregarCamion(request);
          redirectAttributes.addFlashAttribute("mensajeExito", "Camión registrado con éxito.");
      } catch (BackendNoDisponibleException e) {
          throw e;
      } catch (Exception e) {
          redirectAttributes.addFlashAttribute("mensajeError", "Error al agregar camión: " + e.getMessage());
      }
      return "redirect:/personaAdministradora/camiones";
  }

  @PostMapping("/camiones/{id}/eliminar")
  @PreAuthorize("hasAuthority('GESTIONAR_CAMIONES')")
  public String eliminarCamion(@PathVariable("id") String id, RedirectAttributes redirectAttributes) {
      try {
          logisticaApiService.eliminarCamion(id);
          redirectAttributes.addFlashAttribute("mensajeExito", "Camión eliminado correctamente.");
      } catch (BackendNoDisponibleException e) {
          throw e;
      } catch (Exception e) {
          redirectAttributes.addFlashAttribute("mensajeError", "No se pudo eliminar el camión: " + e.getMessage());
      }
      return "redirect:/personaAdministradora/camiones";
  }



  @GetMapping("/ranking")
  @PreAuthorize("hasAuthority('VER_RANKING')")
  public String ranking(
      @RequestParam(required = false) String periodo,
      @RequestParam(required = false) Integer mes,
      @RequestParam(required = false) Integer anio,
      Model model) {
    long inicioMs = System.currentTimeMillis();
    LocalDate hoy = AppClock.now().toLocalDate();
    int mesConsulta = hoy.getMonthValue();
    int anioConsulta = hoy.getYear();
    boolean periodoExplicito = false;

    if (periodo != null && periodo.matches("^\\d{4}-\\d{1,2}$")) {
      String[] partes = periodo.split("-");
      anioConsulta = Integer.parseInt(partes[0]);
      mesConsulta = Integer.parseInt(partes[1]);
      periodoExplicito = true;
    } else {
      if (mes != null && mes >= 1 && mes <= 12) {
        mesConsulta = mes;
        periodoExplicito = true;
      }
      if (anio != null && anio >= 2000) {
        anioConsulta = anio;
        periodoExplicito = true;
      }
    }

    if (!periodoExplicito) {
      RankingResponseDto ultimo = incentivosApiService.obtenerRanking(null, null);
      if (ultimo != null && ultimo.getTotal() > 0 && ultimo.mes() != null && ultimo.anio() != null) {
        mesConsulta = ultimo.mes();
        anioConsulta = ultimo.anio();
      }
    }

    RankingResponseDto rankingResponse = incentivosApiService.obtenerRanking(mesConsulta, anioConsulta);
    List<DonanteRankingItemDto> ranking = rankingResponse != null ? rankingResponse.getDonantesOEmpty() : List.of();
    int totalDonantes = rankingResponse != null ? rankingResponse.getTotal() : ranking.size();

    String periodoSeleccionado = String.format("%04d-%02d", anioConsulta, mesConsulta);
    String nombreMes = Month.of(mesConsulta).getDisplayName(TextStyle.FULL, new Locale("es", "ES"));
    nombreMes = Character.toUpperCase(nombreMes.charAt(0)) + nombreMes.substring(1);
    String periodoTexto = nombreMes + " " + anioConsulta;

    // Generar opciones de período para los últimos 8 meses
    List<PeriodoOpcion> opcionesPeriodo = new ArrayList<>();
    LocalDate cursor = LocalDate.of(hoy.getYear(), hoy.getMonthValue(), 1);
    for (int i = 0; i < 8; i++) {
        String val = String.format("%04d-%02d", cursor.getYear(), cursor.getMonthValue());
        String mesNombre = cursor.getMonth().getDisplayName(TextStyle.FULL, new Locale("es", "ES"));
        mesNombre = Character.toUpperCase(mesNombre.charAt(0)) + mesNombre.substring(1);
        String label = mesNombre + " " + cursor.getYear();
        opcionesPeriodo.add(new PeriodoOpcion(val, label));
        cursor = cursor.minusMonths(1);
    }

    // El período inicial puede ser anterior a la ventana de ocho meses.
    boolean periodoEnOpciones = opcionesPeriodo.stream()
        .anyMatch(opcion -> opcion.valor().equals(periodoSeleccionado));
    if (!periodoEnOpciones) {
      opcionesPeriodo.add(0, new PeriodoOpcion(periodoSeleccionado, periodoTexto));
    }

    model.addAttribute("ranking", ranking);
    model.addAttribute("totalDonantes", totalDonantes);
    model.addAttribute("periodoSeleccionado", periodoSeleccionado);
    model.addAttribute("periodoTexto", periodoTexto);
    model.addAttribute("opcionesPeriodo", opcionesPeriodo);
    model.addAttribute("mesSeleccionado", mesConsulta);
    model.addAttribute("anioSeleccionado", anioConsulta);
    model.addAttribute("titulo", "Ranking");
    model.addAttribute("vistaActual", "ranking");
    String lider = ranking.isEmpty() ? "N/A"
        : (ranking.get(0).nombreUsuario() + " (" + ranking.get(0).cantidadDonaciones() + " donaciones)");
    log.info("[Flujo 8] Persona Administradora consultó ranking mensual (/personaAdministradora/ranking): periodo={}, totalDonantes={}, puesto1='{}', tiempo={} ms.",
        periodoSeleccionado, totalDonantes, lider, System.currentTimeMillis() - inicioMs);
    return "personaAdministradora/ranking";
  }

  @PostMapping("/ranking/generar")
  @PreAuthorize("hasAuthority('VER_RANKING')")
  public String generarRanking(
      @RequestParam String periodo,
      RedirectAttributes redirectAttributes) {
    Integer mes = null;
    Integer anio = null;
    if (periodo != null && periodo.matches("^\\d{4}-\\d{1,2}$")) {
      String[] partes = periodo.split("-");
      anio = Integer.parseInt(partes[0]);
      mes = Integer.parseInt(partes[1]);
    }

    if (mes == null || mes < 1 || mes > 12 || anio == null || anio < 2000) {
      redirectAttributes.addFlashAttribute("error", "El período seleccionado no es válido.");
      return "redirect:/personaAdministradora/ranking";
    }

    RankingResponseDto response = incentivosApiService.generarRanking(mes, anio);
    if (response == null) {
      redirectAttributes.addFlashAttribute("error", "No se pudo generar el ranking. Intentá de nuevo.");
    } else {
      redirectAttributes.addFlashAttribute("exito", "Ranking generado correctamente para " + periodo + ".");
    }
    return "redirect:/personaAdministradora/ranking?periodo=" + periodo;
  }

  public record PeriodoOpcion(String valor, String etiqueta) {}

  @GetMapping("/registrarDonante")
  @PreAuthorize("hasAuthority('REGISTRAR_DONANTE')")
  public String registrarDonante(Model model) {
    model.addAttribute("titulo", "Registrar donante");
    model.addAttribute("vistaActual", "registrarDonante");
    return "personaAdministradora/registrarDonante";
  }

  @PostMapping("/registrarDonante")
  @PreAuthorize("hasAuthority('REGISTRAR_DONANTE')")
  public String procesarRegistroDonante(
      @ModelAttribute RegistroDonanteAdminForm form,
      RedirectAttributes redirectAttributes) {
    try {
      UsuarioResponseDTO usuarioCreado = null;
      if (form.username() != null && !form.username().isBlank()) {
        usuarioCreado = authApiService.registrar(
            form.username(), form.password(), form.confirmPassword(),
            form.nombreRazonSocial(), "DONANTE");
      }
      donanteApiService.registrarDesdeFormulario(form, usuarioCreado != null ? usuarioCreado.id() : null);
      if (usuarioCreado != null) {
        redirectAttributes.addFlashAttribute("exito",
            "El donante \"" + form.nombreRazonSocial() + "\" se registró correctamente con el usuario " + form.username() + ".");
      } else {
        redirectAttributes.addFlashAttribute("exito",
            "El donante \"" + form.nombreRazonSocial() + "\" se registró correctamente.");
      }
    } catch (BackendNoDisponibleException e) {
      throw e;
    } catch (Exception e) {
      log.error("Error al registrar donante: {}", e.getMessage());
      redirectAttributes.addFlashAttribute("error", "No se pudo registrar el donante: " + e.getMessage());
    }
    return "redirect:/personaAdministradora/registrarDonante";
  }

  @PostMapping("/importarDonantesCsv")
  @PreAuthorize("hasAuthority('REGISTRAR_DONANTE')")
  public String importarDonantesCsv(
      @RequestParam("archivoCsv") MultipartFile archivoCsv,
      RedirectAttributes redirectAttributes) {
    long inicioMs = System.currentTimeMillis();
    String nombreArchivo = archivoCsv != null ? archivoCsv.getOriginalFilename() : "null";
    long tamanoBytes = archivoCsv != null ? archivoCsv.getSize() : 0L;
    log.info("[Flujo 1] Persona Administradora inició carga masiva CSV desde el panel: archivo='{}', tamano={} bytes.",
        nombreArchivo, tamanoBytes);
    try {
      if (archivoCsv == null || archivoCsv.isEmpty()) {
        log.warn("[Flujo 1] Carga masiva CSV cancelada: archivo nulo o vacío (archivo='{}').", nombreArchivo);
        redirectAttributes.addFlashAttribute("error", "Por favor seleccione un archivo CSV válido.");
        return "redirect:/personaAdministradora/registrarDonante";
      }

      List<DonanteDto> importados = donanteApiService.importarDonantesCsv(archivoCsv);
      long duracionMs = System.currentTimeMillis() - inicioMs;
      if (importados != null && !importados.isEmpty()) {
        log.info("[Flujo 1] Carga masiva CSV completada en panel administrador: archivo='{}', donantesImportados={}, tiempoTotal={} ms.",
            nombreArchivo, importados.size(), duracionMs);
        redirectAttributes.addFlashAttribute("exito",
            "Se importaron exitosamente " + importados.size() + " donantes mediante OpenCSV en el backend y se generaron sus credenciales de acceso.");
      } else {
        log.warn("[Flujo 1] El backend finalizó la importación de '{}' sin donantes importados ({} ms).",
            nombreArchivo, duracionMs);
        redirectAttributes.addFlashAttribute("error", "No se pudo importar ningún donante del archivo.");
      }
    } catch (BackendNoDisponibleException e) {
      throw e;
    } catch (Exception e) {
      long duracionMs = System.currentTimeMillis() - inicioMs;
      log.error("[Flujo 1] Error al importar donantes desde CSV '{}' ({} ms): {}",
          nombreArchivo, duracionMs, e.getMessage(), e);
      redirectAttributes.addFlashAttribute("error", "Error al procesar el archivo CSV: " + e.getMessage());
    }
    return "redirect:/personaAdministradora/registrarDonante";
  }

  @GetMapping("/registrarRepresentante")
  @PreAuthorize("hasAnyAuthority('CREAR_ENTIDAD_BENEFICIARIA', 'EDITAR_DONANTES', 'REGISTRAR_DONANTE')")
  public String registrarRepresentante(
      @RequestParam(name = "idDonante", required = false) Long idDonante,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (idDonante == null) {
      return "redirect:/personaAdministradora/gestionDeDonantes";
    }
    try {
      DonanteDto donante = donanteApiService.obtenerPorId(idDonante);
      if (donante == null) {
        return "redirect:/personaAdministradora/gestionDeDonantes";
      }
      model.addAttribute("donante", donante);
      model.addAttribute("titulo", "Registrar representante");
      model.addAttribute("vistaActual", "registrarRepresentante");
      return "personaAdministradora/registrarRepresentante";
    } catch (BackendNoDisponibleException e) {
      throw e;
    } catch (Exception e) {
      log.error("Error al cargar persona jurídica {} para registrar representante: {}", idDonante, e.getMessage());
      redirectAttributes.addFlashAttribute("error", "No se pudo encontrar la persona jurídica seleccionada.");
      return "redirect:/personaAdministradora/gestionDeDonantes";
    }
  }

  @PostMapping("/registrarRepresentante")
  @PreAuthorize("hasAnyAuthority('CREAR_ENTIDAD_BENEFICIARIA', 'EDITAR_DONANTES', 'REGISTRAR_DONANTE')")
  public String procesarRegistroRepresentante(
      @RequestParam("idDonante") Long idDonante,
      @RequestParam("nombreRepresentante") String nombreRepresentante,
      @RequestParam("apellidoRepresentante") String apellidoRepresentante,
      @RequestParam("emailRepresentante") String emailRepresentante,
      @RequestParam("telefonoRepresentante") String telefonoRepresentante,
      RedirectAttributes redirectAttributes) {
    try {
      donanteApiService.agregarRepresentante(idDonante, nombreRepresentante, apellidoRepresentante, emailRepresentante, telefonoRepresentante);
      redirectAttributes.addFlashAttribute("exito", "Representante registrado correctamente.");
      return "redirect:/personaAdministradora/gestionDeDonantes#modalRepresentantes-" + idDonante;
    } catch (BackendNoDisponibleException e) {
      throw e;
    } catch (Exception e) {
      log.error("Error al registrar representante para donante {}: {}", idDonante, e.getMessage());
      redirectAttributes.addFlashAttribute("error", "No se pudo registrar el representante: " + e.getMessage());
      return "redirect:/personaAdministradora/registrarRepresentante?idDonante=" + idDonante;
    }
  }

  @PostMapping("/donantes/{idDonante}/representantes/{idRepresentante}/editar")
  @PreAuthorize("hasAuthority('EDITAR_DONANTES')")
  public String editarRepresentante(
      @PathVariable("idDonante") Long idDonante,
      @PathVariable("idRepresentante") Long idRepresentante,
      @RequestParam("nombreRepresentante") String nombreRepresentante,
      @RequestParam("apellidoRepresentante") String apellidoRepresentante,
      @RequestParam("correoRepresentante") String correoRepresentante,
      @RequestParam("telefonoRepresentante") String telefonoRepresentante,
      RedirectAttributes redirectAttributes) {
    try {
      donanteApiService.editarRepresentante(idDonante, idRepresentante, nombreRepresentante, apellidoRepresentante, correoRepresentante, telefonoRepresentante);
      redirectAttributes.addFlashAttribute("exito", "Representante actualizado correctamente.");
    } catch (BackendNoDisponibleException e) {
      throw e;
    } catch (Exception e) {
      log.error("Error al editar representante {} del donante {}: {}", idRepresentante, idDonante, e.getMessage());
      redirectAttributes.addFlashAttribute("error", "No se pudo editar el representante: " + e.getMessage());
    }
    return "redirect:/personaAdministradora/gestionDeDonantes#modalRepresentantes-" + idDonante;
  }

  @PostMapping("/donantes/{idDonante}/representantes/{idRepresentante}/eliminar")
  @PreAuthorize("hasAnyAuthority('EDITAR_DONANTES', 'ELIMINAR_DONANTES')")
  public String eliminarRepresentante(
      @PathVariable("idDonante") Long idDonante,
      @PathVariable("idRepresentante") Long idRepresentante,
      RedirectAttributes redirectAttributes) {
    try {
      donanteApiService.eliminarRepresentante(idDonante, idRepresentante);
      redirectAttributes.addFlashAttribute("exito", "Representante eliminado correctamente.");
    } catch (BackendNoDisponibleException e) {
      throw e;
    } catch (Exception e) {
      log.error("Error al eliminar representante {} del donante {}: {}", idRepresentante, idDonante, e.getMessage());
      redirectAttributes.addFlashAttribute("error", "No se pudo eliminar el representante: " + e.getMessage());
    }
    return "redirect:/personaAdministradora/gestionDeDonantes#modalRepresentantes-" + idDonante;
  }

  @GetMapping("/registrarEntidadBeneficiaria")
  @PreAuthorize("hasAuthority('CREAR_ENTIDAD_BENEFICIARIA')")
  public String registrarEntidadBeneficiaria(Model model) {
    model.addAttribute("titulo", "Registrar entidad beneficiaria");
    model.addAttribute("vistaActual", "registrarEntidadBeneficiaria");
    return "personaAdministradora/registrarEntidadBeneficiaria";
  }

  @PostMapping("/registrarEntidadBeneficiaria")
  @PreAuthorize("hasAuthority('CREAR_ENTIDAD_BENEFICIARIA')")
  public String procesarRegistroEntidadBeneficiaria(
      @ModelAttribute RegistroEntidadBeneficiariaForm form,
      Model model,
      RedirectAttributes redirectAttributes) {
    try {
      UsuarioResponseDTO usuarioCreado = authApiService.registrar(
          form.username(), form.password(), form.confirmPassword(),
          form.razonSocial(), "ENTIDAD_BENEFICIARIA");
      EntidadBeneficiariaDTO entidad = entidadBeneficiariaApiService.crear(
          form.toRequest(usuarioCreado != null ? usuarioCreado.id() : null));
      redirectAttributes.addFlashAttribute("exito",
          "La entidad \"" + entidad.razonSocial() + "\" se registró correctamente.");
      return "redirect:/personaAdministradora/registrarEntidadBeneficiaria";
    } catch (BackendNoDisponibleException e) {
      throw e;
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
  @PreAuthorize("hasAuthority('DAR_DE_BAJA_DONATE')")
  public String bajaDonante(@PathVariable("id") Long id) {
      donanteApiService.darDeBajaDonante(id);
      return "redirect:/personaAdministradora/gestionDeDonantes";
  }

  @PostMapping("/donantes/{id}/alta")
  @PreAuthorize("hasAuthority('DAR_DE_ALTA_DONATE')")
  public String altaDonante(@PathVariable("id") Long id) {
      donanteApiService.darDeAltaDonante(id);
      return "redirect:/personaAdministradora/gestionDeDonantes";
  }

  private String formatearErrores(Map<String, String> errores) {
    String detalles = errores.entrySet().stream()
        .map(entry -> entry.getKey() + entry.getValue())
        .collect(Collectors.joining("<br>"));

    return "Corrija los siguientes errores antes de volver a enviar:<br>" + detalles + "<br>";
  }

  @GetMapping("/notificaciones")
  public String notificaciones(HttpSession session, Model model) {
    model.addAttribute("titulo", "Notificaciones de Administración");
    model.addAttribute("vistaActual", "notificaciones");

    Long idUsuarioAuth = (Long) session.getAttribute("idUsuarioAuth");
    if (idUsuarioAuth == null) {
      idUsuarioAuth = 1L; // Fallback al admin general
    }
    List<NotificationResponseDto> notificaciones = notificacionesApiService != null
        ? notificacionesApiService.obtenerMisNotificaciones(idUsuarioAuth)
        : List.of();
    model.addAttribute("notificaciones", notificaciones);

    return "personaAdministradora/notificaciones";
  }
}
