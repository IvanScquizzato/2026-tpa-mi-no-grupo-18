package ar.edu.utn.frba.dds.logisticaService.main.repositories.impl;

import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.entrega.Entrega;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.entrega.TipoDeEstadoEntrega;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.donacionesService.main.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class EntregaRepositoryImpl implements EntregaRepository {
    private final List<Entrega> entregas = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public List<Entrega> findAll() {
        return new ArrayList<>(entregas);
    }

    @Override
    public Optional<Entrega> findById(Long id) {
        return entregas.stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    @Override
    public Optional<Entrega> findByCodigo(String codigo) {
        if (codigo == null || !codigo.contains("-")) {
            return Optional.empty();
        }
        try {
            // "ENT-001" -> ["ENT", "001"] -> Long.valueOf("001") -> 1L
            String idString = codigo.split("-")[1];
            Long id = Long.valueOf(idString);
            return this.findById(id);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            return Optional.empty();
        }
    }

    @Override
    public Long guardar(Entrega entrega) {
        if (entrega.getId() == null) {
            entrega.setId(generadorId.siguiente());
            entregas.add(entrega);
        } else {
            this.findById(entrega.getId()).ifPresent(e -> {
                entregas.remove(e);
                entregas.add(entrega);
            });
        }
        return entrega.getId();
    }

    @Override
    public List<Entrega> findPendientes() {
        return entregas.stream()
                .filter(e -> !e.getEstadosEntrega().isEmpty() && 
                        e.getEstadosEntrega().getLast().getTipoEstadoEntrega() == TipoDeEstadoEntrega.PENDIENTE)
                .collect(Collectors.toList());
    }
}
