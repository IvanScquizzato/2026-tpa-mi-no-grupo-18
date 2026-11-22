package ar.edu.utn.frba.dds.incentivos.main.controllers;

import ar.edu.utn.frba.dds.incentivos.main.dtos.RankingResponse;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.RankingDonantes;
import ar.edu.utn.frba.dds.incentivos.main.services.RankingService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping({"/ranking", "/incentivos/ranking"})
public class RankingController {

    private final RankingService rankingService;

    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasAuthority('VER_RANKING')")
    public RankingResponse obtenerRanking(
            @RequestParam(name = "mes", required = false) Integer mes,
            @RequestParam(name = "anio", required = false) Integer anio) {
        long inicioMs = System.currentTimeMillis();
        log.info("[Flujo 8] [Incentivos-Controller] Solicitud GET /ranking recibida: mes={}, anio={}.", mes, anio);
        RankingDonantes ranking = rankingService.obtenerRankingPorPeriodo(mes, anio);
        RankingResponse response;
        if (ranking == null) {
            log.warn("[Flujo 8] [Incentivos-Controller] No se encontró ranking generado para período: mes={}, anio={}.", mes, anio);
            response = new RankingResponse(null, mes, anio, null, List.of(), 0);
        } else {
            response = RankingResponse.from(ranking);
        }
        log.info("[Flujo 8] [Incentivos-Controller] GET /ranking completado en {} ms: {} donantes encontrados para período={}-{}.",
                System.currentTimeMillis() - inicioMs, response.totalDonantes(), response.anio(), response.mes());
        return response;
    }
}
