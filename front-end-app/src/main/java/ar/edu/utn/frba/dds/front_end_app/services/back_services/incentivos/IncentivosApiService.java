package ar.edu.utn.frba.dds.front_end_app.services.back_services.incentivos;

import ar.edu.utn.frba.dds.front_end_app.dto.IncentivosVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.InsigniaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.MisionResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.ranking.RankingResponseDto;
import ar.edu.utn.frba.dds.front_end_app.exceptions.BackendNoDisponibleException;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.incentivos.mapper.IncentivosMapper;
import ar.edu.utn.frba.dds.front_end_app.services.internal.WebApiCallerService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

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
        long inicioMs = System.currentTimeMillis();
        try {
            log.info("[Flujo 8] Consultando ranking mensual en incentivos-service: mes={}, anio={}.", mes, anio);
            UriComponentsBuilder uriBuilder = UriComponentsBuilder
                .fromUriString(incentivosServiceUrl + "/ranking");
            if (mes != null) {
                uriBuilder.queryParam("mes", mes);
            }
            if (anio != null) {
                uriBuilder.queryParam("anio", anio);
            }
            String url = uriBuilder.toUriString();
            RankingResponseDto response = webApiCaller.get(url, RankingResponseDto.class);
            log.debug("[Flujo 8] Ranking mensual recibido desde incentivos-service (mes={}, anio={}): totalDonantes={}, tiempo={} ms.",
                mes, anio, response != null ? response.getTotal() : 0, System.currentTimeMillis() - inicioMs);
            return response;
        } catch (Exception e) {
            log.error("[Flujo 8] [Flujo Resiliencia] Error al obtener ranking de incentivos-service {} ({} ms): {}",
                incentivosServiceUrl, System.currentTimeMillis() - inicioMs, e.getMessage(), e);
            return null;
        }
    }

    /**
     * {@code incentivos-service} solo expone misiones completadas e insignias obtenidas
     * (sin prefijo de path, puerto propio). El resto de la vista (categorias, progreso,
     * catalogo de insignias bloqueadas) lo completa {@link IncentivosMapper} con fallback.
     */
    public IncentivosVistaDto obtenerIncentivos(Long donanteId) {
        long inicioMs = System.currentTimeMillis();
        try {
            log.info("[Flujo 8] Consultando misiones e insignias en incentivos-service para donanteId={}.", donanteId);
            List<MisionResponse> misiones = webApiCaller.getList(
                incentivosServiceUrl + "/incentivos/" + donanteId + "/misiones",
                MisionResponse.class
            );

            List<InsigniaResponse> insignias = webApiCaller.getList(
                incentivosServiceUrl + "/incentivos/" + donanteId + "/insignias",
                InsigniaResponse.class
            );

            IncentivosVistaDto vista = IncentivosMapper.combinar(
                misiones != null ? misiones : List.<MisionResponse>of(),
                insignias != null ? insignias : List.<InsigniaResponse>of()
            );
            log.debug("[Flujo 8] Incentivos combinados para donanteId={}: misionesCompletadas={}, insigniasObtenidas={}, tiempo={} ms.",
                donanteId, misiones != null ? misiones.size() : 0, insignias != null ? insignias.size() : 0,
                System.currentTimeMillis() - inicioMs);
            return vista;
        } catch (Exception e) {
            log.error("[Flujo 8] [Flujo Resiliencia] Error al obtener incentivos de {} para donanteId={} ({} ms): {}",
                incentivosServiceUrl, donanteId, System.currentTimeMillis() - inicioMs, e.getMessage(), e);
            throw new BackendNoDisponibleException("incentivos-service", e);
        }
    }
}