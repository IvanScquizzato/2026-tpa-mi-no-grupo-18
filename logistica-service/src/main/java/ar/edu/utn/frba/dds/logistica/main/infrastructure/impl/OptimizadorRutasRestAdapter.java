package ar.edu.utn.frba.dds.logistica.main.infrastructure.impl;

import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.PollingRoutingResult;
import ar.edu.utn.frba.dds.logistica.main.dtos.requestApiRutas.RequestApiRutas;
import ar.edu.utn.frba.dds.logistica.main.infrastructure.OptimizadorRutasAdapter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
public class OptimizadorRutasRestAdapter implements OptimizadorRutasAdapter {
    private final RestTemplate restTemplate;
    private final String apiUrl;
    private final String apiKey;
    @Setter
    private int intentosMaximos = 3;

    public OptimizadorRutasRestAdapter(
            RestTemplate restTemplate,
            @Value("${rutasApi.url}") String apiUrl,
            @Value("${rutasApi.apiKey}") String apiKey) {
        this.restTemplate = restTemplate;
        this.apiUrl = apiUrl;
        this.apiKey = apiKey;
    }

  @Override
    public void solicitarPlanificacion(RequestApiRutas request) {
        String uri = this.apiUrl + "/v1/plan-route";
        log.info("[Flujo 5] [OptimizadorAdapter] Enviando POST de planificación de rutas a {}: requestId={}, deliveries={}, trucks={}.",
                uri, request != null ? request.requestId() : null,
                (request != null && request.deliveries() != null) ? request.deliveries().size() : 0,
                (request != null && request.trucks() != null) ? request.trucks().size() : 0);
        comunicarseConApi(uri, request, Void.class, HttpMethod.POST);
    }

    @Override
    public PollingRoutingResult consultarEstado(String requestId) {
        String uri = this.apiUrl + "/v1/plan-route/" + requestId;
        log.debug("[Flujo 5] [OptimizadorAdapter] Consultando estado de planificación (GET): requestId={}, uri={}", requestId, uri);
        ResponseEntity<PollingRoutingResult> response = comunicarseConApi(uri, null, PollingRoutingResult.class, HttpMethod.GET);
        return response != null ? response.getBody() : null;
    }

    private <T> ResponseEntity<T> comunicarseConApi(String uri, RequestApiRutas request, Class<T> responseType, HttpMethod metodo) {
        int intentosActuales = 0;
        long tiempoDeEspera = 1000;
        while (intentosActuales < intentosMaximos) {
            try {
                long inicioMs = System.currentTimeMillis();
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(apiKey);

                ResponseEntity<T> response = restTemplate.exchange(
                        uri,
                        metodo,
                        new HttpEntity<>(request, headers),
                        responseType
                );
                log.debug("[Flujo 5] [OptimizadorAdapter] {} {} respondido con HTTP {} en {} ms.",
                        metodo, uri, response != null ? response.getStatusCode().value() : "null",
                        System.currentTimeMillis() - inicioMs);
                return response;
            } catch (HttpServerErrorException e) {
                intentosActuales++;
                log.warn("[Flujo 5] [Flujo Resiliencia] [OptimizadorAdapter] Error 5xx en {} {} (intento {}/{}): {}",
                        metodo, uri, intentosActuales, intentosMaximos, e.getMessage());
                if (intentosActuales == intentosMaximos) { throw e; }
                try {
                    Thread.sleep(tiempoDeEspera);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Hilo interrumpido durante el reintento", ie);
                }
                tiempoDeEspera *= 2;
            } catch (HttpClientErrorException e) {
                log.error("[Flujo 5] [OptimizadorAdapter] Error cliente 4xx en {} {}: {}", metodo, uri, e.getMessage());
                throw e;
            } catch (RuntimeException e) {
                log.error("[Flujo 5] [Flujo Resiliencia] [OptimizadorAdapter] Error de comunicación con API de optimización de rutas ({} {}): {}",
                        metodo, uri, e.getMessage());
                throw e;
            } catch (Exception e) {
                log.error("[Flujo 5] [OptimizadorAdapter] Error inesperado al invocar API de rutas ({} {}): {}",
                        metodo, uri, e.getMessage(), e);
                throw new RuntimeException("Error inesperado en postApi", e);
            }
        }
        return null;
    }
}