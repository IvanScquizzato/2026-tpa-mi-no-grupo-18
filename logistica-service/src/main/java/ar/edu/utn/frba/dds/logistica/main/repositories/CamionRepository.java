package ar.edu.utn.frba.dds.logistica.main.repositories;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Camion;
import java.util.List;
import java.util.Optional;

public interface CamionRepository {
    List<Camion> findAll();
    Optional<Camion> findById(Long id);
    Long guardar(Camion camion);
    void eliminar(Long id);
}
