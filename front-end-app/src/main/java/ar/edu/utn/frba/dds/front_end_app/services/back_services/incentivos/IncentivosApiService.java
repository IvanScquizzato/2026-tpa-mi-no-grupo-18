package ar.edu.utn.frba.dds.front_end_app.services.back_services.incentivos;

import ar.edu.utn.frba.dds.front_end_app.dto.ranking.RankingResponseDto;
import ar.edu.utn.frba.dds.front_end_app.services.internal.WebApiCallerService;
import ar.edu.utn.frba.dds.front_end_app.dto.IncentivosVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.InsigniaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.MisionResponse;
import ar.edu.utn.frba.dds.front_end_app.exceptions.BackendNoDisponibleException;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.incentivos.mapper.IncentivosMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Duration;
import java.util.List;

@Service
public class IncentivosApiService {

    private static final Logger log = LoggerFactory.getLogger(IncentivosApiService.class);
    private final String incentivosServiceUrl;
    private final WebApiCallerService webApiCaller;

    public IncentivosApiService(
            @Value("${incentivos.service.url:http://localhost:8081}") String incentivosServiceUrl,
            WebApiCallerService webApiCaller) {
        this.incentivosServiceUrl = incentivosServiceUrl;
        this.webApiCaller = webApiCaller;
    }

    public RankingResponseDto obtenerRanking(Integer mes, Integer anio) {
        try {
            log.info("Llamando a incentivos-service para obtener ranking: mes={}, anio={}", mes, anio);
            UriComponentsBuilder uriBuilder = UriComponentsBuilder
                    .fromUriString(incentivosServiceUrl + "/ranking");
            if (mes != null) {
                uriBuilder.queryParam("mes", mes);
            }
            if (anio != null) {
                uriBuilder.queryParam("anio", anio);
            }
            String url = uriBuilder.toUriString();
            return webApiCaller.get(url, RankingResponseDto.class);
        } catch (Exception e) {
            log.error("Error al obtener ranking de incentivos-service {}: {}", incentivosServiceUrl, e.getMessage());
            return null;
        }
    }

    /**
     * {@code incentivos-service} solo expone misiones completadas e insignias obtenidas
     * (sin prefijo de path, puerto propio). El resto de la vista (categorias, progreso,
     * catalogo de insignias bloqueadas) lo completa {@link IncentivosMapper} con fallback.
     */
    public IncentivosVistaDto obtenerIncentivos(Long donanteId) {
        try {
            List<MisionResponse> misiones = webClient
                    .get()
                    .uri(incentivosServiceUrl + "/incentivos/" + donanteId + "/misiones")
                    .retrieve()
                    .bodyToFlux(MisionResponse.class)
                    .collectList()
                    .timeout(Duration.ofSeconds(5))
                    .block();

            List<InsigniaResponse> insignias = webClient
                    .get()
                    .uri(incentivosServiceUrl + "/incentivos/" + donanteId + "/insignias")
                    .retrieve()
                    .bodyToFlux(InsigniaResponse.class)
                    .collectList()
                    .timeout(Duration.ofSeconds(5))
                    .block();

            return IncentivosMapper.combinar(
                    misiones != null ? misiones : List.of(),
                    insignias != null ? insignias : List.of());
        } catch (Exception e) {
            log.error("Error al obtener incentivos de {} para donante {}: {}", incentivosServiceUrl, donanteId, e.getMessage());
            throw new BackendNoDisponibleException("incentivos-service", e);
        }
    }
}
