package ar.edu.utn.frba.dds.donaciones.main.repositories;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.EstadoEventoPendiente;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.EventoPendiente;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventoPendienteRepository extends JpaRepository<EventoPendiente, Long> {
  List<EventoPendiente> findByEstadoOrderByCreadoEnAscIdAsc(EstadoEventoPendiente estado);
}
