package ar.edu.utn.frba.dds.logistica.main.repositories.impl;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.EstadoEventoPendiente;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.EventoPendiente;
import ar.edu.utn.frba.dds.logistica.main.repositories.EventoPendienteRepository;
import dev.morphia.Datastore;
import dev.morphia.DeleteOptions;
import dev.morphia.query.FindOptions;
import dev.morphia.query.Sort;
import dev.morphia.query.filters.Filters;
import dev.morphia.transactions.MorphiaSession;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class EventoPendienteRepositoryImpl implements EventoPendienteRepository {
  private final Datastore datastore;

  public EventoPendienteRepositoryImpl(Datastore datastore) {
    this.datastore = datastore;
  }

  @Override
  public EventoPendiente guardar(EventoPendiente evento) {
    return datastore.save(evento);
  }

  @Override
  public EventoPendiente guardar(EventoPendiente evento, MorphiaSession session) {
    return session.save(evento);
  }

  @Override
  public Optional<EventoPendiente> findById(String id) {
    return Optional.ofNullable(
        datastore.find(EventoPendiente.class).filter(Filters.eq("id", id)).first());
  }

  @Override
  public Optional<EventoPendiente> findById(String id, MorphiaSession session) {
    return Optional.ofNullable(
        session.find(EventoPendiente.class).filter(Filters.eq("id", id)).first());
  }

  @Override
  public List<EventoPendiente> findByEstadoOrderByCreadoEnAscIdAsc(
      EstadoEventoPendiente estado) {
    return datastore.find(EventoPendiente.class, new FindOptions()
            .sort(Sort.ascending("creadoEn"), Sort.ascending("id")))
        .filter(Filters.eq("estado", estado))
        .iterator()
        .toList();
  }

  @Override
  public List<EventoPendiente> findAll() {
    return datastore.find(EventoPendiente.class).iterator().toList();
  }

  @Override
  public void deleteAll() {
    datastore.find(EventoPendiente.class).delete(new DeleteOptions().multi(true));
  }
}
