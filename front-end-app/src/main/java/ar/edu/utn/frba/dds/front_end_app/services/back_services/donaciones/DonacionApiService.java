package ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones;

import ar.edu.utn.frba.dds.front_end_app.dto.donante.CambiarEstadoRequest;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonacionResponse;
import ar.edu.utn.frba.dds.front_end_app.services.internal.WebApiCallerService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DonacionApiService {

    private static final Logger log = LoggerFactory.getLogger(DonacionApiService.class);
    private final String donacionesServiceUrl;
    private final WebApiCallerService webApiCaller;

    public DonacionApiService(
            @Value("${donaciones.service.url:http://localhost:8080/donaciones-service}") String donacionesServiceUrl,
            WebApiCallerService webApiCaller) {
        this.donacionesServiceUrl = donacionesServiceUrl;
        this.webApiCaller = webApiCaller;
    }

    public List<DonacionResponse> getDonacionesByNecesidad(Long idNecesidad) {
        try {
            String url = donacionesServiceUrl + "/donaciones?idNecesidad=" + idNecesidad;
            log.info("Llamando a donaciones-service en: {}", url);

            return webApiCaller.getList(url, DonacionResponse.class);
        } catch (Exception e) {
            log.error("Error al obtener donaciones de necesidad de {}: {}", donacionesServiceUrl, e.getMessage());
            return null;
        }
    }

    public void confirmarDonacion(Long donacionId, CambiarEstadoRequest request) {
        try {
            String url = donacionesServiceUrl + "/donaciones/" + donacionId.toString() + "/estado";
            log.info("Llamando a donaciones-service en: {}", url);

            webApiCaller.patch(url, request, Void.class);
        } catch (Exception e) {
            log.error("Error al confirmar donacion: {}", e.getMessage());
        }
    }
}
