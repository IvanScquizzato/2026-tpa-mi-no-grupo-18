package ar.edu.utn.frba.dds.logisticaService.main.repositories;

import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.PlanificadorRutaRequest;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.transporte.Ruta;

import java.util.List;
import java.util.Optional;

public interface PlanificadorRutasRepository {
    Long guardar(PlanificadorRutaRequest planificadorRutaRequest);
    Optional<PlanificadorRutaRequest> findById(Long id);
    void eliminar(Long id);
    List<PlanificadorRutaRequest> findAll();
}
