package ar.edu.utn.frba.dds.logistica.main.repositories;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.EstadoEventoPendiente;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.EventoPendiente;
import dev.morphia.transactions.MorphiaSession;
import java.util.List;
import java.util.Optional;

public interface EventoPendienteRepository {
  EventoPendiente guardar(EventoPendiente evento);

  EventoPendiente guardar(EventoPendiente evento, MorphiaSession session);

  Optional<EventoPendiente> findById(String id);

  Optional<EventoPendiente> findById(String id, MorphiaSession session);

  List<EventoPendiente> findByEstadoOrderByCreadoEnAscIdAsc(EstadoEventoPendiente estado);

  List<EventoPendiente> findAll();

  void deleteAll();
}
