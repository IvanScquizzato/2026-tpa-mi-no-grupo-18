package ar.edu.utn.frba.dds.notificacion.main.repositories;

import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.destinatario.TipoDestinatario;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
    List<Notificacion> findByDestinatario_IdDestinatarioOrigenOrderByIdDesc(Long idDestinatarioOrigen);
    List<Notificacion> findByDestinatario_TipoDestinatarioOrderByIdDesc(TipoDestinatario tipoDestinatario);
}
