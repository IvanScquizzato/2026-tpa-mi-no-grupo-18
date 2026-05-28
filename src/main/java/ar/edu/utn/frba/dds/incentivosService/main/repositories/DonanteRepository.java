package ar.edu.utn.frba.dds.incentivosService.main.repositories;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Donante;

import java.util.List;
import java.util.Optional;

public interface DonanteRepository {
    Optional<Donante> findById(Long id);
    void guardar(Donante donante);
    List<Donante> findAll();
}
