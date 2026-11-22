package ar.edu.utn.frba.dds.donaciones.main.infrastructure.impl;

import ar.edu.utn.frba.dds.common.messaging.ContactMethodDto;
import ar.edu.utn.frba.dds.common.messaging.EventsTypeEnum;
import ar.edu.utn.frba.dds.common.messaging.MessagePublisher;
import ar.edu.utn.frba.dds.common.messaging.NotificationDto;
import ar.edu.utn.frba.dds.donaciones.main.dtos.notificacion.MedioDeContactoDto;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.NotificacionClient;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NotificacionRabbitAdapter implements NotificacionClient {

    private static final String ORIGEN = "donaciones-service";
    private static final String SEVERIDAD_GENERAL = "GENERAL";
    private static final String SEVERIDAD_BULK = "BULK";

    private final MessagePublisher messagePublisher;

    public NotificacionRabbitAdapter(MessagePublisher messagePublisher) {
        this.messagePublisher = messagePublisher;
    }

    @Override
    public void notificarInactividad(String nombre, List<MedioDeContactoDto> contactos) {
        notificarInactividad(null, "PERSONA_FISICA", nombre, contactos);
    }

    @Override
    public void notificarInactividad(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos) {
        messagePublisher.notifyUser(SEVERIDAD_BULK,
                armar(EventsTypeEnum.INACTIVIDAD, idUsuarioAuth, tipoDestinatario, nombre, contactos, null, null, null));
    }

    @Override
    public void notificarAsignacionEntidad(String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion) {
        notificarAsignacionEntidad(null, nombre, contactos, detalleDonacion);
    }

    @Override
    public void notificarAsignacionEntidad(Long idUsuarioAuth, String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion) {
        NotificationDto dto = armar(EventsTypeEnum.ASIGNACION_ENTIDAD, idUsuarioAuth, "ENTIDAD", nombre, contactos, detalleDonacion, nombre, null);
        log.info("[Flujo 4] [RabbitMQ] Publicando evento {} (eventId={}) en severidad={} para Entidad '{}' (idUsuarioAuth={}, contactos={}).",
                dto.eventsTypeEnum(), dto.eventId(), SEVERIDAD_GENERAL, nombre, idUsuarioAuth,
                dto.contacts() != null ? dto.contacts().size() : 0);
        messagePublisher.notifyUser(SEVERIDAD_GENERAL, dto);
    }

    @Override
    public void notificarAsignacionDonante(String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion, String nombreEntidad) {
        notificarAsignacionDonante(null, "PERSONA_FISICA", nombre, contactos, detalleDonacion, nombreEntidad);
    }

    @Override
    public void notificarAsignacionDonante(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion, String nombreEntidad) {
        NotificationDto dto = armar(EventsTypeEnum.ASIGNACION_DONANTE, idUsuarioAuth, tipoDestinatario, nombre, contactos, detalleDonacion, nombreEntidad, null);
        log.info("[Flujo 4] [RabbitMQ] Publicando evento {} (eventId={}) en severidad={} para Donante '{}' (idUsuarioAuth={}, entidad='{}', contactos={}).",
                dto.eventsTypeEnum(), dto.eventId(), SEVERIDAD_GENERAL, nombre, idUsuarioAuth, nombreEntidad,
                dto.contacts() != null ? dto.contacts().size() : 0);
        messagePublisher.notifyUser(SEVERIDAD_GENERAL, dto);
    }

    @Override
    public void enviarNotificacionGeneral(String nombre, List<MedioDeContactoDto> contactos, String mensaje) {
        enviarNotificacionGeneral(null, "PERSONA_FISICA", nombre, contactos, mensaje);
    }

    @Override
    public void enviarNotificacionGeneral(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos, String mensaje) {
        List<ContactMethodDto> contactosEvento = contactos == null ? List.of()
                : contactos.stream().map(c -> new ContactMethodDto(c.getValor(), c.getTipo())).toList();
        NotificationDto dto = new NotificationDto(
                UUID.randomUUID(),
                EventsTypeEnum.GENERAL,
                ORIGEN,
                LocalDateTime.now(),
                idUsuarioAuth,
                tipoDestinatario,
                nombre,
                contactosEvento,
                mensaje,
                null,
                null,
                null,
                null,
                null,
                null,
                mensaje != null ? java.util.Map.of("mensaje", mensaje) : null
        );
        log.debug("[Flujo 6] [RabbitMQ] Publicando evento GENERAL (eventId={}) en severidad={} para '{}' (tipo={}, idUsuarioAuth={}).",
                dto.eventId(), SEVERIDAD_GENERAL, nombre, tipoDestinatario, idUsuarioAuth);
        messagePublisher.notifyUser(SEVERIDAD_GENERAL, dto);
    }

    @Override
    public void notificarInicioRuta(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos, String urlSeguimiento, String mensaje) {
        List<ContactMethodDto> contactosEvento = contactos == null ? List.of()
                : contactos.stream().map(c -> new ContactMethodDto(c.getValor(), c.getTipo())).toList();
        NotificationDto dto = new NotificationDto(
                UUID.randomUUID(),
                EventsTypeEnum.INICIO_RUTA,
                ORIGEN,
                LocalDateTime.now(),
                idUsuarioAuth,
                tipoDestinatario,
                nombre,
                contactosEvento,
                mensaje,
                null,
                null,
                null,
                urlSeguimiento,
                null,
                null,
                mensaje != null ? java.util.Map.of("mensaje", mensaje) : null
        );
        log.info("[Flujo 5] [RabbitMQ] Publicando evento INICIO_RUTA (eventId={}) en severidad={} para '{}' (tipo={}, idUsuarioAuth={}, urlSeguimiento='{}').",
                dto.eventId(), SEVERIDAD_GENERAL, nombre, tipoDestinatario, idUsuarioAuth, urlSeguimiento);
        messagePublisher.notifyUser(SEVERIDAD_GENERAL, dto);
    }

    @Override
    public void notificarEntregaFallida(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos, String nombreEntidad, String motivoFalla, String mensaje) {
        List<ContactMethodDto> contactosEvento = contactos == null ? List.of()
                : contactos.stream().map(c -> new ContactMethodDto(c.getValor(), c.getTipo())).toList();
        NotificationDto dto = new NotificationDto(
                UUID.randomUUID(),
                EventsTypeEnum.ENTREGA_FALLIDA,
                ORIGEN,
                LocalDateTime.now(),
                idUsuarioAuth,
                tipoDestinatario,
                nombre,
                contactosEvento,
                mensaje,
                nombreEntidad,
                null,
                null,
                null,
                null,
                motivoFalla,
                mensaje != null ? java.util.Map.of("mensaje", mensaje) : null
        );
        log.info("[Flujo Error 3] [RabbitMQ] Publicando evento ENTREGA_FALLIDA (eventId={}) en severidad={} para '{}' (tipo={}, idUsuarioAuth={}, entidad='{}', motivo='{}', contactos={}).",
                dto.eventId(), SEVERIDAD_GENERAL, nombre, tipoDestinatario, idUsuarioAuth, nombreEntidad, motivoFalla,
                dto.contacts() != null ? dto.contacts().size() : 0);
        messagePublisher.notifyUser(SEVERIDAD_GENERAL, dto);
    }

    @Override
    public void notificarEntregaExitosa(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion, String nombreEntidad, String camionInfo) {
        NotificationDto dto = armar(EventsTypeEnum.ENTREGA_EXITO, idUsuarioAuth, tipoDestinatario, nombre, contactos, detalleDonacion, nombreEntidad, camionInfo);
        log.info("[Flujo 6] [RabbitMQ] Publicando evento ENTREGA_EXITO (eventId={}) en severidad={} para '{}' (tipo={}, idUsuarioAuth={}, entidad='{}', contactos={}).",
                dto.eventId(), SEVERIDAD_GENERAL, nombre, tipoDestinatario, idUsuarioAuth, nombreEntidad,
                dto.contacts() != null ? dto.contacts().size() : 0);
        messagePublisher.notifyUser(SEVERIDAD_GENERAL, dto);
    }

    private NotificationDto armar(
            EventsTypeEnum tipo,
            Long idDestinatarioOrigen,
            String tipoDestinatario,
            String nombre,
            List<MedioDeContactoDto> contactos,
            String detalleDonacion,
            String nombreEntidad,
            String camionInfo
    ) {
        List<ContactMethodDto> contactosEvento = contactos == null ? List.of()
                : contactos.stream().map(c -> new ContactMethodDto(c.getValor(), c.getTipo())).toList();
        return new NotificationDto(
                UUID.randomUUID(),
                tipo,
                ORIGEN,
                LocalDateTime.now(),
                idDestinatarioOrigen,
                tipoDestinatario,
                nombre,
                contactosEvento,
                detalleDonacion,
                nombreEntidad,
                null,
                null,
                null,
                camionInfo,
                null,
                null
        );
    }
}
