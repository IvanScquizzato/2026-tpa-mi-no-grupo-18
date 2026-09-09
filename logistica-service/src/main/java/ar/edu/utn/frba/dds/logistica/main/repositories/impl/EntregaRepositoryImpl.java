package ar.edu.utn.frba.dds.logistica.main.repositories.impl;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.TipoDeEstadoEntrega;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntregaRepository;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import ar.edu.utn.frba.dds.common.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class EntregaRepositoryImpl implements EntregaRepository {
    private final Datastore datastore;
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    public EntregaRepositoryImpl(Datastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public List<Entrega> findAll() {
        return datastore.find(Entrega.class).iterator().toList();
    }

    @Override
    public Optional<Entrega> findById(Long id) {
        return Optional.ofNullable(datastore.find(Entrega.class).filter(Filters.eq("id", id)).first());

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
        }
        datastore.save(entrega);
        return entrega.getId();
    }

    @Override
    public List<Entrega> findPendientes() {
        return findAll().stream()
                .filter(e -> !e.getEstadosEntrega().isEmpty() &&
                        e.getEstadosEntrega().getLast().getTipoEstadoEntrega() == TipoDeEstadoEntrega.PENDIENTE)
                .collect(Collectors.toList());

    }
}
