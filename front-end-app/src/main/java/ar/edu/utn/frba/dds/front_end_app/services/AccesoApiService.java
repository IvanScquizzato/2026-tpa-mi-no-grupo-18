package ar.edu.utn.frba.dds.front_end_app.services;

import ar.edu.utn.frba.dds.front_end_app.dto.DonanteDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Service
public class AccesoApiService {

    private static final Logger log = LoggerFactory.getLogger(AccesoApiService.class);
    private final String donacionesServiceUrl;
    private final WebClient webClient;

    public AccesoApiService(@Value("${donaciones.service.url:http://localhost:8080/donaciones-service}") String donacionesServiceUrl) {
        this.donacionesServiceUrl = donacionesServiceUrl;
        this.webClient = WebClient.builder().build();
    }

    public List<DonanteDto> getAll() {
        try {
            String url = donacionesServiceUrl + "/donantes";
            log.info("Llamando a donaciones-service en: {}", url);

            List<DonanteDto> response = webClient
                .get()
                .uri(url)
                .retrieve()
                .bodyToFlux(DonanteDto.class)
                .collectList()
                .block();

            return response != null ? response : List.of();
        } catch (Exception e) {
            log.error("Error al obtener donantes de {}: {}", donacionesServiceUrl, e.getMessage());
            return List.of();
        }
    }
}
