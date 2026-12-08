package ar.edu.utn.frba.dds.front_end_app.services.back_services.logistica;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.front_end_app.dto.admin.PesajeResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.logistica.ActualizarEstadoEntregaRequest;
import ar.edu.utn.frba.dds.front_end_app.dto.logistica.CamionRequest;
import ar.edu.utn.frba.dds.front_end_app.dto.logistica.CamionResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.logistica.EntregaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.logistica.ParadaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.logistica.PesajeDonacionRequest;
import ar.edu.utn.frba.dds.front_end_app.dto.logistica.RutaResponse;
import ar.edu.utn.frba.dds.front_end_app.services.DonacionService;
import ar.edu.utn.frba.dds.front_end_app.services.internal.WebApiCallerService;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class LogisticaApiService {

    private static final Logger log = LoggerFactory.getLogger(LogisticaApiService.class);
    private final String logisticaServiceUrl;
    private final DonacionService donacionService;
    private final WebApiCallerService webApiCallerService;

    public LogisticaApiService(
        @Value("${logistica.service.url:http://localhost:8083/logistica-service}") String logisticaServiceUrl, DonacionService donacionService,
        WebApiCallerService webApiCallerService) {
        this.logisticaServiceUrl = logisticaServiceUrl;
      this.donacionService = donacionService;
      this.webApiCallerService = webApiCallerService;
    }

    public List<CamionResponse> obtenerTodosLosCamionesConDonaciones() {
        try {
            String url = logisticaServiceUrl + "/camiones";
            log.info("Llamando a logistica-service usando WebApiCallerService: {}", url);

            List<CamionResponse> response = webApiCallerService.getList(url, CamionResponse.class);
            if(response != null) {
                response.forEach(c -> {
                    if (c.getRutaActiva() != null) {
                        c.getRutaActiva().getParadas().forEach(p -> {
                            p.getEntrega()
                                .setDonaciones(p.getEntrega().getDonacionesIds().stream()
                                    .map(donacionService::obtenerDonacion).toList());
                        });
                    }
                });
                return response;
            }
            return List.of();
        } catch (Exception e) {
            log.error("Error al obtener camiones de {}: {}", logisticaServiceUrl, e.getMessage());
            return List.of();
        }
    }

    public void agregarCamion(CamionRequest request) {
        String url = logisticaServiceUrl + "/camiones";
        log.info("Creando camión en logistica-service: {}", url);
        webApiCallerService.post(url, request, CamionResponse.class);
    }

    public void eliminarCamion(String id) {
        String url = logisticaServiceUrl + "/camiones/" + id;
        log.info("Eliminando camión en logistica-service: {}", url);
        webApiCallerService.delete(url);
    }

    public void eliminarCamion(Long id) {
        if (id != null) {
            eliminarCamion(id.toString());
        }
    }

    public void iniciarViaje(String camionId) {
        long inicioMs = System.currentTimeMillis();
        String urlEstado = logisticaServiceUrl + "/camiones/" + camionId + "/estado?estaEnDeposito=false";
        log.info("[Flujo 5] Enviando PATCH de inicio de viaje (camión {} sale del depósito): {}", camionId, urlEstado);
        webApiCallerService.patch(urlEstado, CamionResponse.class);
        log.debug("[Flujo 5] Inicio de viaje confirmado por logistica-service para camión {} en {} ms.",
                camionId, System.currentTimeMillis() - inicioMs);
    }

    public void iniciarViaje(Long camionId) {
        if (camionId != null) {
            iniciarViaje(camionId.toString());
        }
    }

    public void finalizarViaje(String camionId) {
        String urlEstado = logisticaServiceUrl + "/camiones/" + camionId + "/estado?estaEnDeposito=true";
        log.info("Finalizando viaje (camión {} vuelve al depósito): {}", camionId, urlEstado);
        webApiCallerService.patch(urlEstado, CamionResponse.class);
    }

    public CamionResponse buscarCamionPorId(String id) {
        try {
            String url = logisticaServiceUrl + "/camiones/" + id;
            return webApiCallerService.get(url, CamionResponse.class);
        } catch (Exception e) {
            log.error("Error al buscar camión ID {}: {}", id, e.getMessage());
            return null;
        }
    }

    public CamionResponse obtenerCamionPorUsuario(Long idUsuario) {
        try {
            String url = logisticaServiceUrl + "/camiones/usuario/" + idUsuario;
            log.debug("[Flujo 5] Consultando camión del chofer idUsuario={} en logistica-service: {}", idUsuario, url);
            return webApiCallerService.get(url, CamionResponse.class);
        } catch (Exception e) {
            log.warn("[Flujo 5] No se pudo obtener camión asignado al usuario {}: {}", idUsuario, e.getMessage());
            return null;
        }
    }

    public List<RutaResponse> obtenerRutas() {
        try {
            String url = logisticaServiceUrl + "/rutas";
            List<RutaResponse> rutas = webApiCallerService.getList(url, RutaResponse.class);
            return rutas != null ? rutas : List.of();
        } catch (Exception e) {
            log.error("Error al obtener rutas: {}", e.getMessage());
            return List.of();
        }
    }

    public List<ParadaResponse> obtenerParadasDelCamion(CamionResponse camion) {
        if (camion == null) return List.of();
        try {
            if (camion.getRutasIds() != null && !camion.getRutasIds().isEmpty()) {
                // Tomar la última ruta asignada al camión
                Long ultimaRutaId = camion.getRutasIds().get(camion.getRutasIds().size() - 1);
                String url = logisticaServiceUrl + "/rutas/" + ultimaRutaId;
                RutaResponse ruta = webApiCallerService.get(url, RutaResponse.class);
                if (ruta != null && ruta.getParadas() != null) {
                    return ruta.getParadas();
                }
            }
        } catch (Exception e) {
            log.error("Error al obtener paradas del camión {}: {}", camion.getId(), e.getMessage());
        }
        return List.of();
    }

    public boolean tieneRutaFinalizada(CamionResponse camion) {
        if (camion == null || camion.getRutasIds() == null || camion.getRutasIds().isEmpty()) return false;
        try {
            Long ultimaRutaId = camion.getRutasIds().get(camion.getRutasIds().size() - 1);
            String url = logisticaServiceUrl + "/rutas/" + ultimaRutaId;
            RutaResponse ruta = webApiCallerService.get(url, RutaResponse.class);
            if (ruta != null && "VIAJE_FINALIZADO".equalsIgnoreCase(ruta.getEstadoActual())) {
                return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    public void confirmarEntregaExitosaPorDonacion(Long donacionId) {
        if (donacionId == null) return;
        log.debug("[Flujo 6] Buscando entrega en logistica-service asociada a donacionId={} para marcarla EXITOSA.", donacionId);
        try {
            List<RutaResponse> rutas = obtenerRutas();
            Long fallbackEntregaId = null;
            for (int i = rutas.size() - 1; i >= 0; i--) {
                RutaResponse ruta = rutas.get(i);
                if (ruta.getParadas() != null) {
                    for (ParadaResponse parada : ruta.getParadas()) {
                        if (parada.getEntrega() != null && parada.getEntrega().getDonacionesIds() != null
                                && parada.getEntrega().getDonacionesIds().contains(donacionId)) {
                            String estadoEntrega = parada.getEntrega().getEstadoActual();
                            if ("EN_CAMINO".equalsIgnoreCase(estadoEntrega)) {
                                log.info("[Flujo 6] Entrega EN_CAMINO encontrada en logistica-service: donacionId={} -> entregaId={}, rutaId={}.",
                                        donacionId, parada.getEntrega().getId(), ruta.getId());
                                confirmarEntregaExitosa(parada.getEntrega().getId());
                                return;
                            }
                            if (fallbackEntregaId == null && !"EXITOSA".equalsIgnoreCase(estadoEntrega)) {
                                fallbackEntregaId = parada.getEntrega().getId();
                            }
                        }
                    }
                }
            }
            if (fallbackEntregaId != null) {
                log.info("[Flujo 6] Usando entrega fallback en logistica-service para donacionId={}: entregaId={}.",
                        donacionId, fallbackEntregaId);
                confirmarEntregaExitosa(fallbackEntregaId);
            } else {
                log.warn("[Flujo 6] No se encontró ninguna entrega activa en logistica-service que contenga donacionId={}.", donacionId);
            }
        } catch (Exception e) {
            log.warn("[Flujo 6] [Flujo Resiliencia] No se pudo buscar entrega por donacionId={} en logistica-service: {}", donacionId, e.getMessage());
        }
    }

    public void cancelarEntrega(Long entregaId, String motivo) {
        long inicioMs = System.currentTimeMillis();
        String url = logisticaServiceUrl + "/entregas/" + entregaId + "/estado";
        log.info("[Flujo Error 3] Enviando PATCH de entrega no satisfactoria (CANCELADA) a logistica-service: entregaId={}, motivo='{}', url={}",
                entregaId, motivo, url);
        ActualizarEstadoEntregaRequest request = new ActualizarEstadoEntregaRequest(
                "CANCELADA",
                motivo,
                AppClock.now().toLocalDate()
        );
        webApiCallerService.patch(url, request, EntregaResponse.class);
        log.debug("[Flujo Error 3] Entrega no satisfactoria confirmada por logistica-service para entregaId={} en {} ms.",
                entregaId, System.currentTimeMillis() - inicioMs);
    }

    public void confirmarEntregaExitosa(Long entregaId) {
        if (entregaId == null) return;
        long inicioMs = System.currentTimeMillis();
        try {
            String url = logisticaServiceUrl + "/entregas/" + entregaId + "/estado";
            log.info("[Flujo 6] Enviando PATCH para marcar entregaId={} como EXITOSA en logistica-service: url={}", entregaId, url);
            ActualizarEstadoEntregaRequest request = new ActualizarEstadoEntregaRequest(
                    "EXITOSA",
                    "Entrega confirmada y recibida por la entidad con foto de constancia",
                    AppClock.now().toLocalDate()
            );
            webApiCallerService.patch(url, request, EntregaResponse.class);
            log.debug("[Flujo 6] EntregaId={} marcada como EXITOSA en logistica-service en {} ms.",
                    entregaId, System.currentTimeMillis() - inicioMs);
        } catch (Exception e) {
            log.warn("[Flujo 6] [Flujo Resiliencia] No se pudo actualizar entregaId={} a EXITOSA en logistica-service ({} ms): {}",
                    entregaId, System.currentTimeMillis() - inicioMs, e.getMessage());
        }
    }

    public void registrarPesaje(Long donacionId, Double peso, Double volumen) {
        long inicioMs = System.currentTimeMillis();
        String url = logisticaServiceUrl + "/recepcion/pesaje-donacion/" + donacionId;
        log.info("[Flujo 5] Enviando POST de pesaje para donacionId={} a logistica-service: peso={} kg, volumen={} m³, url={}",
                donacionId, peso, volumen, url);
        PesajeDonacionRequest request = new PesajeDonacionRequest(peso, volumen);
        webApiCallerService.post(url, request, String.class);
        log.debug("[Flujo 5] Pesaje confirmado por logistica-service para donacionId={} en {} ms.",
                donacionId, System.currentTimeMillis() - inicioMs);
    }
    public PesajeResponse getPesaje(Long idDonacion){
        String url = logisticaServiceUrl + "/recepcion/pesaje-donacion/" + idDonacion;
        return webApiCallerService.get(url,PesajeResponse.class);
    }
    public List<PesajeResponse> getPesajes(List<Long> idDonaciones){
        if (idDonaciones == null || idDonaciones.isEmpty()) {
            return List.of();
        }

        String idsParam = idDonaciones.stream()
            .map(String::valueOf)
            .collect(Collectors.joining(","));

        String url = logisticaServiceUrl + "/recepcion/pesaje-donacion?ids=" + idsParam;

        return webApiCallerService.getList(url,PesajeResponse.class);
    }
}
