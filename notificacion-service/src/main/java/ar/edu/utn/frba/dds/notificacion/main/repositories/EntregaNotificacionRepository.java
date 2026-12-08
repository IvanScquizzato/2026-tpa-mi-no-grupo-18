package ar.edu.utn.frba.dds.notificacion.main.repositories;

import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion.EntregaNotificacion;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion.EntregaNotificacion.EstadoEntrega;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EntregaNotificacionRepository extends JpaRepository<EntregaNotificacion, Long> {

  List<EntregaNotificacion> findByEstadoAndIntentosLessThan(EstadoEntrega estado, int intentos);
}
