package ar.edu.utn.frba.dds.incentivos.main.services.impl;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.RankingDonantes;
import ar.edu.utn.frba.dds.incentivos.main.repositories.RankingRepository;
import ar.edu.utn.frba.dds.incentivos.main.services.DonanteService;
import ar.edu.utn.frba.dds.incentivos.main.services.RankingService;
import java.time.LocalDate;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class RankingServiceImpl implements RankingService {
    private final RankingRepository rankingRepository;
    private final DonanteService donanteService;

    public RankingServiceImpl(RankingRepository rankingRepository, DonanteService donanteService) {
        this.rankingRepository = rankingRepository;
        this.donanteService = donanteService;
    }

    @Override
    @Transactional
    public RankingDonantes generarRanking() {
        long inicioMs = System.currentTimeMillis();
        LocalDate fecha = AppClock.now().toLocalDate();
        List<Donante> donantes = donanteService.findAll();
        RankingDonantes ranking = new RankingDonantes(fecha, donantes);
        rankingRepository.save(ranking);
        String top1 = (ranking.getRanking() != null && !ranking.getRanking().isEmpty() && ranking.getRanking().get(0).getDonante() != null)
                ? ranking.getRanking().get(0).getDonante().getNombreUsuario()
                : "N/A";
        log.info("[Flujo 8] Ranking mensual de donantes generado y persistido (fecha={}): donantesEvaluados={}, puesto1='{}', tiempo={} ms.",
                fecha, donantes.size(), top1, System.currentTimeMillis() - inicioMs);
        return ranking;
    }

    @Override
    @Transactional
    public Number buscarPosicionDonanteEnRanking(Long id) {
        RankingDonantes ranking = this.generarRanking();
        int posicion = ranking.obtenerPosicion(id);
        log.debug("[Flujo 8] Posición en ranking calculada para donanteId={}: puesto={}.", id, posicion);
        return posicion;
    }

    @Override
    @Transactional(readOnly = true)
    public RankingDonantes obtenerUltimoRanking(Integer top) {
        return rankingRepository.findFirstByOrderByFechaRankingDesc()
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public RankingDonantes obtenerRankingPorPeriodo(Integer mes, Integer anio) {
        if (mes == null && anio == null) {
            return rankingRepository.findFirstByOrderByFechaRankingDesc().orElse(null);
        }

        LocalDate hoy = AppClock.now().toLocalDate();
        int mesFinal = (mes != null && mes >= 1 && mes <= 12) ? mes : hoy.getMonthValue();
        int anioFinal = (anio != null && anio >= 2000) ? anio : hoy.getYear();

        List<RankingDonantes> rankings = rankingRepository.findByAnioAndMes(anioFinal, mesFinal);
        if (!rankings.isEmpty()) {
            log.debug("[Flujo 8] Ranking recuperado de base de datos para {}-{}: {} registros disponibles.",
                    anioFinal, mesFinal, rankings.size());
            return rankings.get(0);
        }

        return null;
    }
}
