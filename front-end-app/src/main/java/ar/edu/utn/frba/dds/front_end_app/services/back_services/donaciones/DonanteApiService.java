package ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones;

import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonanteDto;
import ar.edu.utn.frba.dds.front_end_app.services.internal.WebApiCallerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Service
public class DonanteApiService {

    private static final Logger log = LoggerFactory.getLogger(DonanteApiService.class);
    private final String donacionesServiceUrl;
    private final WebClient webClient;
    // private final WebApiCallerService webApiCaller;

    public DonanteApiService(
            @Value("${donaciones.service.url:http://localhost:8080/donaciones-service}") String donacionesServiceUrl,
            WebApiCallerService webApiCaller) {
        this.donacionesServiceUrl = donacionesServiceUrl;
        this.webClient = WebClient.builder().build();
        // this.webApiCaller = webApiCaller;
    }

    public List<DonanteDto> getAll() {
        return getAll(null, null, null);
    }

    public List<DonanteDto> getAll(String buscar, String tipo, String estado) {
        try {
            log.info("Llamando a donaciones-service para buscar donantes con filtros");
            java.net.URI targetUrl = org.springframework.web.util.UriComponentsBuilder.fromUriString(donacionesServiceUrl + "/donantes/todosIncluyendoInactivos")
                    .queryParamIfPresent("buscar", java.util.Optional.ofNullable(buscar).filter(s -> !s.isEmpty()))
                    .queryParamIfPresent("tipo", java.util.Optional.ofNullable(tipo).filter(s -> !s.isEmpty() && !s.equals("todos")))
                    .queryParamIfPresent("estado", java.util.Optional.ofNullable(estado).filter(s -> !s.isEmpty() && !s.equals("todos")))
                    .build()
                    .toUri();

            List<DonanteDto> response = webClient
                    .get()
                    .uri(targetUrl)
                    .retrieve()
                    .bodyToFlux(DonanteDto.class)
                    .collectList()
                    .block();

            return response != null ? response : List.of();
        } catch (Exception e) {
            log.error("Error al obtener donantes filtrados de {}: {}", donacionesServiceUrl, e.getMessage());
            return List.of();
        }
    }

    public DonanteDto crearDonante(ar.edu.utn.frba.dds.front_end_app.dto.HumanoCreateRequest request) {
        String url = donacionesServiceUrl + "/donantes";
        log.info("Creando donante en donaciones-service: {}", url);

        return webClient
                .post()
                .uri(url)
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(DonanteDto.class)
                .block();
    }

    public DonanteDto obtenerPorIdUsuarioAuth(Long idUsuarioAuth) {
        if (idUsuarioAuth == null) {
            return null;
        }
        try {
            String url = donacionesServiceUrl + "/donantes/usuario/" + idUsuarioAuth;
            log.info("Obteniendo donante por idUsuarioAuth en: {}", url);

            return webClient
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(DonanteDto.class)
                    .block();
        } catch (Exception e) {
            log.error("Error al obtener donante por idUsuarioAuth {}: {}", idUsuarioAuth, e.getMessage());
            return null;
        }
    }

    public void darDeBajaDonante(Long id) {
        String url = donacionesServiceUrl + "/donantes/" + id + "/baja";
        log.info("Dando de baja donante en donaciones-service: {}", url);
        webClient.patch().uri(url).retrieve().bodyToMono(Void.class).block();
    }

    public void darDeAltaDonante(Long id) {
        String url = donacionesServiceUrl + "/donantes/" + id + "/alta";
        log.info("Dando de alta donante en donaciones-service: {}", url);
        webClient.patch().uri(url).retrieve().bodyToMono(Void.class).block();
    }
}




