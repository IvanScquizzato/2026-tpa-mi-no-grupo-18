package ar.edu.utn.frba.dds.logisticaService.main.repositories;

import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.actores.Donante;
import java.util.List;
import java.util.Optional;

public interface DonanteRepository {
    Long guardar(Donante donante);
    Optional<Donante> findById(Long id);
    List<Donante> findAll();
    void eliminar(Long id);
}
