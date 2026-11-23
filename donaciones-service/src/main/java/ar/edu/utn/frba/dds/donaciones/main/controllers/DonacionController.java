package ar.edu.utn.frba.dds.donaciones.main.controllers;


import ar.edu.utn.frba.dds.donaciones.main.dtos.AdministradorRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.CambiarEstadoRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.CasoExitoResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.CrearDonacionRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.EntidadesAyudadasResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.sugerenciaMatch.SugerenciaMatchResponse;
import ar.edu.utn.frba.dds.donaciones.main.services.DonacionService;
import ar.edu.utn.frba.dds.donaciones.main.services.EntidadBeneficiariaService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/donaciones-service/donaciones")
public class DonacionController {

  private final DonacionService donacionService;
  private final EntidadBeneficiariaService entidadBeneficiariaService;
  public DonacionController(DonacionService donacionService, EntidadBeneficiariaService entidadBeneficiariaService) {
    this.donacionService = donacionService;
    this.entidadBeneficiariaService = entidadBeneficiariaService;
  }

  @GetMapping
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('VER_TODAS_LAS_DONACIONES')")
  public List<DonacionResponse> obtenerTodasLasDonaciones() {
    return donacionService.obtenerTodas();
  }
  @GetMapping("/{idDonacion}")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('VER_TODAS_LAS_DONACIONES')")
  public DonacionResponse obtenerDonacionPorId(@PathVariable Long idDonacion) {
    return donacionService.obtenerDonacionPorId(idDonacion);
  }
  @GetMapping("/casos-exito")
  public List<CasoExitoResponse> obtenerCasosExito() {
    long inicioMs = System.currentTimeMillis();
    log.info("[Flujo 6] Solicitud pública GET /donaciones-service/donaciones/casos-exito recibida.");
    List<CasoExitoResponse> casos = donacionService.obtenerCasosExito();
    log.info("[Flujo 6] Endpoint GET /casos-exito completado: {} entregas públicas retornadas en {} ms.",
        casos != null ? casos.size() : 0, System.currentTimeMillis() - inicioMs);
    return casos;
  }

  @GetMapping(params = "idNecesidad")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('VER_TODAS_LAS_DONACIONES') " +
      "or @validadorDeAutorizacion.puedeVerNecesidad(#idNecesidad, authentication)")
  public List<DonacionResponse> obtenerDonacionesPorNecesidad(@RequestParam Long idNecesidad) {
    long inicioMs = System.currentTimeMillis();
    log.debug("[Flujo 7] Solicitud GET /donaciones-service/donaciones?idNecesidad={} recibida.", idNecesidad);
    List<DonacionResponse> donaciones = donacionService.obtenerPorIdNecesidad(idNecesidad);
    log.debug("[Flujo 7] Endpoint GET /donaciones?idNecesidad={} completado: {} donación(es) en {} ms.",
        idNecesidad, donaciones != null ? donaciones.size() : 0, System.currentTimeMillis() - inicioMs);
    return donaciones;
  }

  @GetMapping("/donante/{idDonante}")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('VER_TODAS_LAS_DONACIONES') "  +
      "or @validadorDeAutorizacion.puedeVerDonacionesDeDonante(#idDonante, authentication)")
  public List<DonacionResponse> obtenerDonacionesDeUnDonante(@PathVariable Long idDonante) {
    return donacionService.obtenerDonaciones(idDonante);
  }

  @GetMapping("/donante/{idDonante}/entidades-ayudadas-este-mes")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('VER_TODAS_LAS_DONACIONES') " +
      "or @validadorDeAutorizacion.puedeVerDonacionesDeDonante(#idDonante, authentication)")
  public EntidadesAyudadasResponse contarEntidadesAyudadasEsteMes(@PathVariable Long idDonante) {
    long inicioMs = System.currentTimeMillis();
    EntidadesAyudadasResponse response = donacionService.contarEntidadesAyudadasEsteMes(idDonante);
    log.info("[Flujo 8] Endpoint GET /donaciones/donante/{}/entidades-ayudadas-este-mes completado en {} ms: periodo={}-{}, entidadesAyudadas={}.",
        idDonante, System.currentTimeMillis() - inicioMs, response.anio(), response.mes(), response.cantidad());
    return response;
  }

  @PostMapping
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('REGISTRAR_DONACION') " +
      "or @validadorDeAutorizacion.puedeCrearDonacion(#request, authentication)")
  public List<DonacionResponse> crearDonacion(@RequestBody CrearDonacionRequest request) {
    long inicioMs = System.currentTimeMillis();
    int cantidadBienes = (request != null && request.bienes() != null) ? request.bienes().size() : 0;
    log.info("[Flujo 3] Solicitud POST /donaciones-service/donaciones recibida: donanteId={}, bienesDeclarados={}.",
        request != null ? request.idDonante() : null, cantidadBienes);
    List<DonacionResponse> resultado = donacionService.crearDonacion(request);
    long duracionMs = System.currentTimeMillis() - inicioMs;
    log.info("[Flujo 3] Endpoint POST /donaciones-service/donaciones completado: donacionesGeneradas={}, tiempo={} ms.",
        resultado != null ? resultado.size() : 0, duracionMs);
    return resultado;
  }

  @PatchMapping("/{id}/estado")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('CAMBIAR_ESTADO_DONACION') " +
      "or @validadorDeAutorizacion.puedeActualizarDonacion(#request, #idDonacion, authentication) " +
      "or hasRole('LOGISTICA_SERVICE')")
  public DonacionResponse actualizarEstadoDonacion(@PathVariable("id") Long idDonacion, @RequestBody CambiarEstadoRequest request) {
    long inicioMs = System.currentTimeMillis();
    String nuevoEstado = request != null ? request.nuevoEstado() : null;
    String flujoTag = "ENTREGADA".equalsIgnoreCase(nuevoEstado) ? "[Flujo 6]"
        : ("ENTREGA_FALLIDA".equalsIgnoreCase(nuevoEstado) ? "[Flujo Error 3]" : "[Flujo 5]");
    boolean conFoto = request != null && request.fotoEntrega() != null && !request.fotoEntrega().isBlank();
    log.info("{} Solicitud PATCH /donaciones-service/donaciones/{}/estado recibida: nuevoEstado={}, autor='{}', conFoto={}.",
        flujoTag, idDonacion, nuevoEstado, request != null ? request.autorDelCambio() : null, conFoto);
    DonacionResponse response = this.donacionService.actualizarEstado(idDonacion, request);
    log.info("{} Endpoint PATCH /donaciones/{}/estado completado en {} ms (estadoActual={}).",
        flujoTag, idDonacion, System.currentTimeMillis() - inicioMs, response != null ? response.estado() : null);
    return response;
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('ELIMINAR_DONACION') " +
      "or @validadorDeAutorizacion.puedeEliminarDonacion(#id, authentication)")
  public void eliminarDonacion(@PathVariable Long id) {
    this.donacionService.eliminarDonacion(id);
  }

  @GetMapping("/matcheador")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('VER_MATCHEOS')")
  public List<SugerenciaMatchResponse> mostrarResultadoDeSeleccion(){
    long inicioMs = System.currentTimeMillis();
    log.info("[Flujo 4] Solicitud GET /donaciones-service/donaciones/matcheador recibida.");
    List<SugerenciaMatchResponse> resultado = this.donacionService.sugerenciaDeMatcheoDeDonacion();
    log.info("[Flujo 4] Endpoint GET /matcheador completado: {} sugerencias devueltas en {} ms.",
        resultado != null ? resultado.size() : 0, System.currentTimeMillis() - inicioMs);
    return resultado;
  }

  @PostMapping("/matcheador/ejecutar")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('VER_MATCHEOS', 'SELECCIONAR_MATCHEO')")
  public List<SugerenciaMatchResponse> ejecutarMatcheoADemanda() {
    long inicioMs = System.currentTimeMillis();
    log.info("[Flujo 4] Solicitud POST /donaciones-service/donaciones/matcheador/ejecutar recibida (disparo a demanda).");
    this.donacionService.realizarMatcheoDonaciones();
    List<SugerenciaMatchResponse> resultado = this.donacionService.sugerenciaDeMatcheoDeDonacion();
    log.info("[Flujo 4] Endpoint POST /matcheador/ejecutar completado: {} sugerencias disponibles en {} ms.",
        resultado != null ? resultado.size() : 0, System.currentTimeMillis() - inicioMs);
    return resultado;
  }

  @PostMapping("/matcheador/{idMatcheo}/{idNecesidadRecibidora}")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('SELECCIONAR_MATCHEO')")
  public void seleccionarEntidadParaDonacion(@PathVariable Long idMatcheo, @PathVariable Long idNecesidadRecibidora, @RequestBody(required = false) AdministradorRequest request){
    if (request == null) {
      request = new AdministradorRequest("Administrador");
    }
    long inicioMs = System.currentTimeMillis();
    log.info("[Flujo 4] Solicitud POST /matcheador/{}/{} recibida (autor='{}').",
        idMatcheo, idNecesidadRecibidora, request.autorDelCambio());
    this.donacionService.seleccionarNecesidad(idMatcheo, idNecesidadRecibidora, request);
    log.info("[Flujo 4] Endpoint POST /matcheador/{}/{} completado en {} ms.",
        idMatcheo, idNecesidadRecibidora, System.currentTimeMillis() - inicioMs);
  }
}
