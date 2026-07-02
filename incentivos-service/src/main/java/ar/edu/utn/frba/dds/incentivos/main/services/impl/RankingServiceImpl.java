package ar.edu.utn.frba.dds.incentivos.main.services.impl;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.RankingDonantes;
import ar.edu.utn.frba.dds.incentivos.main.repositories.RankingRepository;
import ar.edu.utn.frba.dds.incentivos.main.services.DonanteService;
import ar.edu.utn.frba.dds.incentivos.main.services.RankingService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RankingServiceImpl implements RankingService {
    private final RankingRepository rankingRepository;
    private final DonanteService donanteService;

    public RankingServiceImpl(RankingRepository rankingRepository, DonanteService donanteService) {
        this.rankingRepository = rankingRepository;
        this.donanteService = donanteService;
    }

    @Override
    public RankingDonantes generarRanking() {
        YearMonth periodo = YearMonth.now();
        List<Donante> todos = donanteService.findAll();

        List<Donante> ordenados = todos.stream()
                .sorted(Comparator.comparingLong(
                        (Donante d) -> d.getMisionesCompletadas().stream()
                                .filter(m -> m.getFechaDeComplecion() != null)
                                .filter(m -> YearMonth.from(m.getFechaDeComplecion()).equals(periodo))
                                .count() 
                ).reversed())
                .toList();

        RankingDonantes ranking = new RankingDonantes();
        ranking.setRanking(ordenados);
        ranking.setFechaRanking(java.time.LocalDate.now());
        ranking.setPeriodo(periodo);
        rankingRepository.guardar(ranking);
        return ranking;
    }

    @Override
    public Number buscarPosicionDonanteEnRanking(Long id) {
        // Regeneramos el ranking para que siempre muestre la posición en tiempo real
        RankingDonantes ranking = this.generarRanking();
        return ranking.obtenerPosicion(id);
    }

    /**
     * TODO: implementar
     */
    @Override
    public RankingDonantes obtenerUltimoRanking(Integer top) {
        return null; // Retorno temporal para que compile
    }

}
