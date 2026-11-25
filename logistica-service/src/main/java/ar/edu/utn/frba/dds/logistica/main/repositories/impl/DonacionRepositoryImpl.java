package ar.edu.utn.frba.dds.logistica.main.repositories.impl;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logistica.main.repositories.DonacionRepository;
import dev.morphia.Datastore;
import dev.morphia.DeleteOptions;
import dev.morphia.query.filters.Filters;
import dev.morphia.transactions.MorphiaSession;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class DonacionRepositoryImpl implements DonacionRepository {
    private final Datastore datastore;

    public DonacionRepositoryImpl(Datastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public List<Donacion> findAll() {
        return datastore.find(Donacion.class).iterator().toList();
    }

    @Override
    public Optional<Donacion> findById(Long id) {
        return Optional.ofNullable(datastore.find(Donacion.class).filter(Filters.eq("id", id)).first());

    }

    @Override
    public Optional<Donacion> findById(Long id, MorphiaSession session) {
        return Optional.ofNullable(session.find(Donacion.class).filter(Filters.eq("id", id)).first());
    }

    @Override
    public List<Donacion> findAllById(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        return datastore.find(Donacion.class)
            .filter(Filters.in("id", ids))
            .iterator()
            .toList();
    }

    @Override
    public void guardar(Donacion donacion) {
        datastore.save(donacion);
    }

    @Override
    public void guardar(Donacion donacion, MorphiaSession session) {
        session.save(donacion);
    }

    @Override
    public void eliminar(Long id) {
        datastore.find(Donacion.class).filter(Filters.eq("id", id)).delete();
    }

    @Override
    public void eliminar(Long id, MorphiaSession session) {
        session.find(Donacion.class).filter(Filters.eq("id", id)).delete();
    }
    @Override
    public void deleteAll() {
        datastore.find(Donacion.class).delete(new DeleteOptions().multi(true));
    }
}
