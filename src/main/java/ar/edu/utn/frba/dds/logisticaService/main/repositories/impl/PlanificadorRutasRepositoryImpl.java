package ar.edu.utn.frba.dds.logisticaService.main.repositories.impl;

import ar.edu.utn.frba.dds.donacionesService.main.utils.GeneradorIdSecuencial;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.requestApiRutas.RequestApiRutas;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.PlanificadorRutaRequest;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.transporte.Ruta;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.PlanificadorRutasRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PlanificadorRutasRepositoryImpl implements PlanificadorRutasRepository {
    private final List<PlanificadorRutaRequest> planificadores = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public Long guardar(PlanificadorRutaRequest planificadorRutaRequest) {
        if (planificadorRutaRequest.getRequestId() == null) {
            planificadorRutaRequest.setRequestId(generadorId.siguiente());
            planificadores.add(planificadorRutaRequest);
        } else {
            eliminar(planificadorRutaRequest.getRequestId());
            planificadores.add(planificadorRutaRequest);
        }
        return planificadorRutaRequest.getRequestId();

    }

    @Override
    public Optional<PlanificadorRutaRequest> findById(Long id) {
        return planificadores.stream().filter(r -> r.getRequestId().equals(id)).findFirst();
    }

    @Override
    public void eliminar(Long id) {
        planificadores.removeIf(r -> r.getRequestId().equals(id));
    }
    @Override
    public List<PlanificadorRutaRequest> findAll() {
        return new ArrayList<>(planificadores);
    }
}
