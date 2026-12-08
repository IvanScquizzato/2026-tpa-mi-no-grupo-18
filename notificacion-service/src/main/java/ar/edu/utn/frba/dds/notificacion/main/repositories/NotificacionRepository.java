package ar.edu.utn.frba.dds.notificacion.main.repositories;

import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.destinatario.TipoDestinatario;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion.Notificacion;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
    List<Notificacion> findByDestinatario_IdDestinatarioOrigenOrderByIdDesc(Long idDestinatarioOrigen);
    List<Notificacion> findByDestinatario_TipoDestinatarioOrderByIdDesc(TipoDestinatario tipoDestinatario);

    @Query("""
        select n from Notificacion n
        where n.eventId = :eventId
          and n.destinatario.idDestinatarioOrigen = :idDestinatarioOrigen
          and n.destinatario.tipoDestinatario = :tipoDestinatario
        """)
    Optional<Notificacion> buscarPorEventoYDestinatario(
        @Param("eventId") UUID eventId,
        @Param("idDestinatarioOrigen") Long idDestinatarioOrigen,
        @Param("tipoDestinatario") TipoDestinatario tipoDestinatario);

    @Query("""
        select n from Notificacion n
        where n.eventId = :eventId
          and n.destinatario.id = :destinatarioId
        """)
    Optional<Notificacion> buscarPorEventoYDestinatarioId(
        @Param("eventId") UUID eventId,
        @Param("destinatarioId") Long destinatarioId);
}
