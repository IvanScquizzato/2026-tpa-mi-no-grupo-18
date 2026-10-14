package ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones;

import ar.edu.utn.frba.dds.front_end_app.dto.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.EntidadDetalleVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.EntidadVistaDto;
import ar.edu.utn.frba.dds.front_end_app.exceptions.BackendNoDisponibleException;
import ar.edu.utn.frba.dds.front_end_app.exceptions.NotFoundException;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.mapper.EntidadDetalleMapper;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.mapper.EntidadVistaMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import org.springframework.web.util.UriComponentsBuilder;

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
        return obtenerConFiltros(null, null);
    }

    /**
     * Lista con filtros opcionales. Valores blank se omiten (no filtran).
     */
    public List<EntidadVistaDto> obtenerConFiltros(String busqueda, String tipo) {
        try {
            String url = construirUrl(donacionesServiceUrl, busqueda, tipo);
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

    /** Construye la URL con query params; blank = ausente (no filtra). */
    static String construirUrl(String base, String busqueda, String tipo) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(base + "/entidades-beneficiarias");
        if (busqueda != null && !busqueda.isBlank()) {
            builder.queryParam("busqueda", busqueda);
        }
        if (tipo != null && !tipo.isBlank()) {
            builder.queryParam("tipo", tipo);
        }
        return builder.build().encode().toUriString();
    }

    public EntidadDetalleVistaDto obtenerPorId(Long id) {
        try {
            String url = donacionesServiceUrl + "/entidades-beneficiarias/" + id;
            log.info("Llamando a donaciones-service en: {}", url);

            //llamada directa con WebClient (swap a WebApiCallerService.get cuando exista token en sesion)
            EntidadBeneficiariaResponse response = webClient
                    .get()
                    .uri(url)
                    .retrieve()
                    .onStatus(s -> s.value() == 404,
                        r -> Mono.error(new NotFoundException("entidad beneficiaria", String.valueOf(id))))
                    .bodyToMono(EntidadBeneficiariaResponse.class)
                    .timeout(Duration.ofSeconds(5))
                    .block();

            //con WebApiCallerService (necesito token en sesion):
            // EntidadBeneficiariaResponse response = webApiCaller.get(url, EntidadBeneficiariaResponse.class);

            if (response == null) {
                throw new BackendNoDisponibleException("donaciones-service",
                    new IllegalStateException("respuesta vacia de " + url));
            }
            return EntidadDetalleMapper.aVista(response);
        } catch (NotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error al obtener entidad beneficiaria {} de {}: {}", id, donacionesServiceUrl, e.getMessage());
            throw new BackendNoDisponibleException("donaciones-service", e);
        }
    }
}
