package ar.edu.utn.frba.dds.front_end_app.services.back_services.logistica;

import ar.edu.utn.frba.dds.front_end_app.dto.logistica.CamionRequest;
import ar.edu.utn.frba.dds.front_end_app.dto.logistica.CamionResponse;
import ar.edu.utn.frba.dds.front_end_app.services.internal.WebApiCallerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LogisticaApiService {

    private static final Logger log = LoggerFactory.getLogger(LogisticaApiService.class);
    private final String logisticaServiceUrl;
    private final WebApiCallerService webApiCallerService;

    public LogisticaApiService(
            @Value("${logistica.service.url:http://localhost:8083/logistica-service}") String logisticaServiceUrl,
            WebApiCallerService webApiCallerService) {
        this.logisticaServiceUrl = logisticaServiceUrl;
        this.webApiCallerService = webApiCallerService;
    }

    public List<CamionResponse> obtenerTodosLosCamiones() {
        try {
            String url = logisticaServiceUrl + "/camiones";
            log.info("Llamando a logistica-service usando WebApiCallerService: {}", url);

            List<CamionResponse> response = webApiCallerService.getList(url, CamionResponse.class);

            return response != null ? response : List.of();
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
        // 1. Pegarle al endpoint de CamionController iniciarViaje
        try {
            String urlCamion = logisticaServiceUrl + "/camiones/" + camionId + "/iniciar-viaje";
            log.info("Llamando a CamionController iniciarViaje en: {}", urlCamion);
            webApiCallerService.patch(urlCamion, CamionResponse.class);
        } catch (Exception e) {
            log.error("Error al iniciar viaje para el camión {}: {}", camionId, e.getMessage());
        }

        // 2. Asegurar actualización de estado si hiciera falta
        try {
            String urlEstado = logisticaServiceUrl + "/camiones/" + camionId + "/estado?estaEnDeposito=false";
            log.info("Llamando a CamionController modificarEstado en: {}", urlEstado);
            webApiCallerService.patch(urlEstado, CamionResponse.class);
        } catch (Exception e) {
            log.debug("Aviso al actualizar estado del camión {}: {}", camionId, e.getMessage());
        }
    }

    public void iniciarViaje(Long camionId) {
        if (camionId != null) {
            iniciarViaje(camionId.toString());
        }
    }
}
