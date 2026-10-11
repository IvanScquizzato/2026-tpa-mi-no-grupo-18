package ar.edu.utn.frba.dds.front_end_app.services.back_services.logistica;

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

    public void iniciarViaje(Long camionId) {
        // 1. Pegarle al endpoint de RutaController "iniciarRuta"
        try {
            String urlRuta = logisticaServiceUrl + "/rutas/" + camionId + "/iniciar-ruta";
            log.info("Llamando a RutaController iniciarRuta en: {}", urlRuta);
            webApiCallerService.patch(urlRuta, "Administrador", Object.class);
        } catch (Exception e) {
            log.error("Error al iniciar ruta para el camión {}: {}", camionId, e.getMessage());
        }

        // 2. Actualizar el estado del camión en CamionController de 'en deposito' a 'en camino' (estaEnDeposito = false)
        try {
            String urlCamion = logisticaServiceUrl + "/camiones/" + camionId + "/estado?estaEnDeposito=false";
            log.info("Llamando a CamionController modificarEstado en: {}", urlCamion);
            webApiCallerService.patch(urlCamion, CamionResponse.class);
        } catch (Exception e) {
            log.error("Error al actualizar estado del camión {}: {}", camionId, e.getMessage());
        }
    }
}
