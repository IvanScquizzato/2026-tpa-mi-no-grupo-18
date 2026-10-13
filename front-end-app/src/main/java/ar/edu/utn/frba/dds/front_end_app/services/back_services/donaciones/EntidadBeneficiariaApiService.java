package ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones;

import ar.edu.utn.frba.dds.front_end_app.dto.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.EntidadVistaDto;
import ar.edu.utn.frba.dds.front_end_app.exceptions.BackendNoDisponibleException;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.mapper.EntidadVistaMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;

@Service
public class EntidadBeneficiariaApiService {

    private static final Logger log = LoggerFactory.getLogger(EntidadBeneficiariaApiService.class);
    private final String donacionesServiceUrl;
    private final WebClient webClient;

    public EntidadBeneficiariaApiService(
            @Value("${donaciones.service.url:http://localhost:8080/donaciones-service}") String donacionesServiceUrl) {
        this.donacionesServiceUrl = donacionesServiceUrl;
        this.webClient = WebClient.builder().build();
    }

    public List<EntidadVistaDto> obtenerTodas() {
        try {
            String url = donacionesServiceUrl + "/entidades-beneficiarias";
            log.info("Llamando a donaciones-service en: {}", url);

            //llamada directa con WebClient (swap a WebApiCallerService.getList cuando exista token en sesion)
            List<EntidadBeneficiariaResponse> response = webClient
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToFlux(EntidadBeneficiariaResponse.class)
                    .collectList()
                    .timeout(Duration.ofSeconds(5))
                    .block();

            //con WebApiCallerService (necesito token en sesion):
            // List<EntidadBeneficiariaResponse> response = webApiCaller.getList(url, EntidadBeneficiariaResponse.class);

            return EntidadVistaMapper.aVista(response != null ? response : List.of());
        } catch (Exception e) {
            log.error("Error al obtener entidades beneficiarias de {}: {}", donacionesServiceUrl, e.getMessage());
            throw new BackendNoDisponibleException("donaciones-service", e);
        }
    }
}
