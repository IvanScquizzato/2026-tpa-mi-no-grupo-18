package ar.edu.utn.frba.dds.logistica.main.repositories.impl;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Camion;
import ar.edu.utn.frba.dds.logistica.main.repositories.CamionRepository;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import ar.edu.utn.frba.dds.common.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class CamionRepositoryImpl implements CamionRepository {
    private final Datastore datastore;
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    public CamionRepositoryImpl(Datastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public List<Camion> findAll() {
        return datastore.find(Camion.class).iterator().toList();
    }

    @Override
    public Optional<Camion> findById(Long id) {
        return Optional.ofNullable(datastore.find(Camion.class).filter(Filters.eq("id", id)).first());

    }

    @Override
    public Long guardar(Camion camion) {
        if (camion.getId() == null) {
            camion.setId(generadorId.siguiente());
        }

        datastore.save(camion);

        return camion.getId();
    }

    @Override
    public void eliminar(Long id) {
        datastore.find(Camion.class).filter(Filters.eq("id", id)).delete();
    }
}
