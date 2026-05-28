package ar.edu.utn.frba.dds.incentivosService.main.repositories;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.RankingDonantes;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface RankingRepository {
    void guardar(RankingDonantes ranking);
    Optional<RankingDonantes> findUltimoRanking();
}
