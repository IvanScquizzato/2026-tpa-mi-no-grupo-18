package ar.edu.utn.frba.dds.logisticaService.main.repositories.impl;

import ar.edu.utn.frba.dds.donacionesService.main.utils.GeneradorIdSecuencial;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.PlanificadorRutaRequest;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.PlanificadorRutasRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PlanificadorRutasRepositoryImpl implements PlanificadorRutasRepository {
    private final List<PlanificadorRutaRequest> planificadores = new ArrayList<>();

    @Override
    public String guardar(PlanificadorRutaRequest planificadorRutaRequest) {
        if (planificadorRutaRequest.getRequestId() == null) {
            planificadorRutaRequest.setRequestId( UUID.randomUUID().toString());
            planificadores.add(planificadorRutaRequest);
        } else {
            eliminar(planificadorRutaRequest.getRequestId());
            planificadores.add(planificadorRutaRequest);
        }
        return planificadorRutaRequest.getRequestId();

    }

    @Override
    public Optional<PlanificadorRutaRequest> findById(String id) {
        return planificadores.stream().filter(r -> r.getRequestId().equals(id)).findFirst();
    }

    @Override
    public void eliminar(String id) {
        planificadores.removeIf(r -> r.getRequestId().equals(id));
    }
    @Override
    public List<PlanificadorRutaRequest> findAll() {
        return new ArrayList<>(planificadores);
    }
}
