package ar.edu.utn.frba.dds.front_end_app.services.back_services.incentivos;

import ar.edu.utn.frba.dds.front_end_app.dto.ranking.RankingResponseDto;
import ar.edu.utn.frba.dds.front_end_app.services.internal.WebApiCallerService;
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
}
