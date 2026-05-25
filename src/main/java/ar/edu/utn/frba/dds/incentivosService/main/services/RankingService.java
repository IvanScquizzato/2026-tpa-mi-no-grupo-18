package ar.edu.utn.frba.dds.incentivosService.main.services;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Donante;

import java.util.List;

public interface RankingService {
    void generarRanking();
    Number buscarPosicionDonanteEnRanking(Long id);
}
