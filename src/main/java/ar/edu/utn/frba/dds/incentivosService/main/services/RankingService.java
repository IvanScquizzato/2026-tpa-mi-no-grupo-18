package ar.edu.utn.frba.dds.incentivosService.main.services;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.RankingDonantes;

import java.util.List;

public interface RankingService {
    RankingDonantes generarRanking();
    Number buscarPosicionDonanteEnRanking(Long id);
}
