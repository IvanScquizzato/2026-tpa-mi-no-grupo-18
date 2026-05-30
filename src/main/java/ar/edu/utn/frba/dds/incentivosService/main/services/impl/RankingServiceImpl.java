package ar.edu.utn.frba.dds.incentivosService.main.services.impl;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.RankingDonantes;
import ar.edu.utn.frba.dds.incentivosService.main.repositories.RankingRepository;
import ar.edu.utn.frba.dds.incentivosService.main.services.DonanteService;
import ar.edu.utn.frba.dds.incentivosService.main.services.RankingService;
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
        YearMonth mesAnterior = YearMonth.now().minusMonths(1);
        List<Donante> todos = donanteService.findAll();

        List<Donante> ordenados = todos.stream()
                .sorted(Comparator.comparingLong(
                        (Donante d) -> d.getMisionesCompletadas().stream()
                                .filter(m -> m.getFechaDeComplecion() != null)
                                .filter(m -> YearMonth.from(m.getFechaDeComplecion()).equals(mesAnterior))
                                .count()
                ).reversed())
                .toList();

        RankingDonantes ranking = new RankingDonantes(mesAnterior, ordenados);
        rankingRepository.guardar(ranking);
        return ranking;
    }

    @Override
    public Number buscarPosicionDonanteEnRanking(Long id) {
        RankingDonantes ranking = rankingRepository.findUltimoRanking().orElseGet(this::generarRanking);
        return ranking.obtenerPosicion(id);
    }
}
