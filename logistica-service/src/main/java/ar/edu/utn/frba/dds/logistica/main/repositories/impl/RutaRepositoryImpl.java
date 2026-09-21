package ar.edu.utn.frba.dds.logistica.main.repositories.impl;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Ruta;
import ar.edu.utn.frba.dds.logistica.main.repositories.RutaRepository;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import ar.edu.utn.frba.dds.common.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class RutaRepositoryImpl implements RutaRepository {
    private final Datastore datastore;
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    public RutaRepositoryImpl(Datastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public Long guardar(Ruta ruta) {
        if (ruta.getId() == null) {
            ruta.setId(generadorId.siguiente());
        }
        datastore.save(ruta);
        return ruta.getId();
    }

    @Override
    public Optional<Ruta> findById(Long id) {
        return Optional.ofNullable(datastore.find(Ruta.class).filter(Filters.eq("id", id)).first());
    }

    @Override
    public List<Ruta> findAll() {
        return datastore.find(Ruta.class).iterator().toList();
    }

    @Override
    public void eliminar(Long id) {
        datastore.find(Ruta.class).filter(Filters.eq("id", id)).delete();
    }
}
