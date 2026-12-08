package ar.edu.utn.frba.dds.incentivos.main.services.impl;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.RankingDonantes;
import ar.edu.utn.frba.dds.incentivos.main.repositories.RankingRepository;
import ar.edu.utn.frba.dds.incentivos.main.services.DonanteService;
import ar.edu.utn.frba.dds.incentivos.main.services.RankingService;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class RankingServiceImpl implements RankingService {
    private static final String ZONA = "America/Argentina/Buenos_Aires";

    private final RankingRepository rankingRepository;
    private final DonanteService donanteService;

    public RankingServiceImpl(RankingRepository rankingRepository, DonanteService donanteService) {
        this.rankingRepository = rankingRepository;
        this.donanteService = donanteService;
    }

    @Override
    @Transactional
    public RankingDonantes generarRanking(YearMonth periodo) {
        long inicioMs = System.currentTimeMillis();
        List<RankingDonantes> existentes =
                rankingRepository.findByAnioAndMes(periodo.getYear(), periodo.getMonthValue());
        existentes.forEach(rankingRepository::delete);

        LocalDate fecha = periodo.atDay(1);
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
    public RankingDonantes generarRanking() {
        return generarRanking(YearMonth.now(ZoneId.of(ZONA)));
    }

    @Override
    @Transactional(readOnly = true)
    public Number buscarPosicionDonanteEnRanking(Long id) {
        RankingDonantes ranking = obtenerUltimoRankingConDatos();
        int posicion = ranking != null ? ranking.obtenerPosicion(id) : 0;
        log.debug("[Flujo 8] Posición en ranking calculada para donanteId={}: puesto={}.", id, posicion);
        return posicion;
    }

    @Override
    @Transactional(readOnly = true)
    public RankingDonantes obtenerUltimoRanking(Integer top) {
        return obtenerUltimoRankingConDatos();
    }

    @Override
    @Transactional(readOnly = true)
    public RankingDonantes obtenerUltimoRankingConDatos() {
        return rankingRepository.findConDatos(PageRequest.of(0, 1))
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public RankingDonantes obtenerRankingPorPeriodo(Integer mes, Integer anio) {
        if (mes == null && anio == null) {
            return obtenerUltimoRankingConDatos();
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
