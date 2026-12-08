package ar.edu.utn.frba.dds.donaciones.main.infrastructure.impl;

import ar.edu.utn.frba.dds.common.messaging.ContactMethodDto;
import ar.edu.utn.frba.dds.common.messaging.EventIdGenerator;
import ar.edu.utn.frba.dds.common.messaging.EventsTypeEnum;
import ar.edu.utn.frba.dds.common.messaging.MessagePublisher;
import ar.edu.utn.frba.dds.common.messaging.NotificationDto;
import ar.edu.utn.frba.dds.donaciones.main.dtos.notificacion.MedioDeContactoDto;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.NotificacionClient;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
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
        List<ContactMethodDto> contactosEvento = mapear(contactos);
        UUID eventId = EventIdGenerator.generarConPeriodoMensual(
            ORIGEN, EventsTypeEnum.INACTIVIDAD, idUsuarioAuth, nombre);
        NotificationDto dto = new NotificationDto(
            eventId,
            EventsTypeEnum.INACTIVIDAD,
            ORIGEN,
            LocalDateTime.now(),
            idUsuarioAuth,
            tipoDestinatario,
            nombre,
            contactosEvento,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null
        );
        publicar(SEVERIDAD_BULK, dto, nombre, idUsuarioAuth);
    }

    @Override
    public void notificarAsignacionEntidad(String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion) {
        notificarAsignacionEntidad(null, nombre, contactos, detalleDonacion, null);
    }

    @Override
    public void notificarAsignacionEntidad(Long idUsuarioAuth, String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion) {
        notificarAsignacionEntidad(idUsuarioAuth, nombre, contactos, detalleDonacion, null);
    }

    @Override
    public void notificarAsignacionEntidad(Long idUsuarioAuth, String nombre, List<MedioDeContactoDto> contactos,
                                           String detalleDonacion, Long referenciaEvento) {
        List<ContactMethodDto> contactosEvento = mapear(contactos);
        UUID eventId = eventId(EventsTypeEnum.ASIGNACION_ENTIDAD, idUsuarioAuth, referenciaEvento, nombre, detalleDonacion);
        NotificationDto dto = new NotificationDto(
            eventId,
            EventsTypeEnum.ASIGNACION_ENTIDAD,
            ORIGEN,
            LocalDateTime.now(),
            idUsuarioAuth,
            "ENTIDAD",
            nombre,
            contactosEvento,
            detalleDonacion,
            nombre,
            null,
            null,
            null,
            null,
            null,
            null
        );
        publicar(SEVERIDAD_GENERAL, dto, nombre, idUsuarioAuth);
    }

    @Override
    public void notificarAsignacionDonante(String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion, String nombreEntidad) {
        notificarAsignacionDonante(null, "PERSONA_FISICA", nombre, contactos, detalleDonacion, nombreEntidad, null);
    }

    @Override
    public void notificarAsignacionDonante(Long idUsuarioAuth, String tipoDestinatario, String nombre,
                                           List<MedioDeContactoDto> contactos, String detalleDonacion, String nombreEntidad) {
        notificarAsignacionDonante(idUsuarioAuth, tipoDestinatario, nombre, contactos, detalleDonacion, nombreEntidad, null);
    }

    @Override
    public void notificarAsignacionDonante(Long idUsuarioAuth, String tipoDestinatario, String nombre,
                                           List<MedioDeContactoDto> contactos, String detalleDonacion,
                                           String nombreEntidad, Long referenciaEvento) {
        List<ContactMethodDto> contactosEvento = mapear(contactos);
        UUID eventId = eventId(EventsTypeEnum.ASIGNACION_DONANTE, idUsuarioAuth, referenciaEvento,
            nombre, detalleDonacion, nombreEntidad);
        NotificationDto dto = new NotificationDto(
            eventId,
            EventsTypeEnum.ASIGNACION_DONANTE,
            ORIGEN,
            LocalDateTime.now(),
            idUsuarioAuth,
            tipoDestinatario,
            nombre,
            contactosEvento,
            detalleDonacion,
            nombreEntidad,
            null,
            null,
            null,
            null,
            null,
            null
        );
        publicar(SEVERIDAD_GENERAL, dto, nombre, idUsuarioAuth);
    }

    @Override
    public void enviarNotificacionGeneral(String nombre, List<MedioDeContactoDto> contactos, String mensaje) {
        enviarNotificacionGeneral(null, "PERSONA_FISICA", nombre, contactos, mensaje, null);
    }

    @Override
    public void enviarNotificacionGeneral(Long idUsuarioAuth, String tipoDestinatario, String nombre,
                                          List<MedioDeContactoDto> contactos, String mensaje) {
        enviarNotificacionGeneral(idUsuarioAuth, tipoDestinatario, nombre, contactos, mensaje, null);
    }

    @Override
    public void enviarNotificacionGeneral(Long idUsuarioAuth, String tipoDestinatario, String nombre,
                                          List<MedioDeContactoDto> contactos, String mensaje, Long referenciaEvento) {
        List<ContactMethodDto> contactosEvento = mapear(contactos);
        UUID eventId = eventId(EventsTypeEnum.GENERAL, idUsuarioAuth, referenciaEvento, nombre, mensaje);
        NotificationDto dto = new NotificationDto(
            eventId,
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
            mensaje != null ? Map.of("mensaje", mensaje) : null
        );
        publicar(SEVERIDAD_GENERAL, dto, nombre, idUsuarioAuth);
    }

    @Override
    public void notificarInicioRuta(Long idUsuarioAuth, String tipoDestinatario, String nombre,
                                    List<MedioDeContactoDto> contactos, String urlSeguimiento, String mensaje) {
        notificarInicioRuta(idUsuarioAuth, tipoDestinatario, nombre, contactos, urlSeguimiento, mensaje, null);
    }

    @Override
    public void notificarInicioRuta(Long idUsuarioAuth, String tipoDestinatario, String nombre,
                                    List<MedioDeContactoDto> contactos, String urlSeguimiento, String mensaje,
                                    Long referenciaEvento) {
        List<ContactMethodDto> contactosEvento = mapear(contactos);
        UUID eventId = eventId(EventsTypeEnum.INICIO_RUTA, idUsuarioAuth, referenciaEvento,
            tipoDestinatario, urlSeguimiento, mensaje);
        NotificationDto dto = new NotificationDto(
            eventId,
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
            mensaje != null ? Map.of("mensaje", mensaje) : null
        );
        publicar(SEVERIDAD_GENERAL, dto, nombre, idUsuarioAuth);
    }

    @Override
    public void notificarEntregaFallida(Long idUsuarioAuth, String tipoDestinatario, String nombre,
                                        List<MedioDeContactoDto> contactos, String nombreEntidad,
                                        String motivoFalla, String mensaje) {
        notificarEntregaFallida(idUsuarioAuth, tipoDestinatario, nombre, contactos, nombreEntidad, motivoFalla, mensaje, null);
    }

    @Override
    public void notificarEntregaFallida(Long idUsuarioAuth, String tipoDestinatario, String nombre,
                                        List<MedioDeContactoDto> contactos, String nombreEntidad,
                                        String motivoFalla, String mensaje, Long referenciaEvento) {
        List<ContactMethodDto> contactosEvento = mapear(contactos);
        UUID eventId = eventId(EventsTypeEnum.ENTREGA_FALLIDA, idUsuarioAuth, referenciaEvento,
            nombreEntidad, motivoFalla, mensaje);
        NotificationDto dto = new NotificationDto(
            eventId,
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
            mensaje != null ? Map.of("mensaje", mensaje) : null
        );
        publicar(SEVERIDAD_GENERAL, dto, nombre, idUsuarioAuth);
    }

    @Override
    public void notificarEntregaExitosa(Long idUsuarioAuth, String tipoDestinatario, String nombre,
                                        List<MedioDeContactoDto> contactos, String detalleDonacion,
                                        String nombreEntidad, String camionInfo) {
        notificarEntregaExitosa(idUsuarioAuth, tipoDestinatario, nombre, contactos, detalleDonacion, nombreEntidad, camionInfo, null);
    }

    @Override
    public void notificarEntregaExitosa(Long idUsuarioAuth, String tipoDestinatario, String nombre,
                                        List<MedioDeContactoDto> contactos, String detalleDonacion,
                                        String nombreEntidad, String camionInfo, Long referenciaEvento) {
        List<ContactMethodDto> contactosEvento = mapear(contactos);
        UUID eventId = eventId(EventsTypeEnum.ENTREGA_EXITO, idUsuarioAuth, referenciaEvento,
            detalleDonacion, nombreEntidad, camionInfo);
        NotificationDto dto = new NotificationDto(
            eventId,
            EventsTypeEnum.ENTREGA_EXITO,
            ORIGEN,
            LocalDateTime.now(),
            idUsuarioAuth,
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
        publicar(SEVERIDAD_GENERAL, dto, nombre, idUsuarioAuth);
    }

    private void publicar(String severidad, NotificationDto dto, String nombre, Long idUsuarioAuth) {
        log.info("[RabbitMQ] Publicando evento {} (eventId={}) en severidad={} para '{}' (idUsuarioAuth={}).",
            dto.eventsTypeEnum(), dto.eventId(), severidad, nombre, idUsuarioAuth);
        messagePublisher.notifyUser(severidad, dto);
    }

    private List<ContactMethodDto> mapear(List<MedioDeContactoDto> contactos) {
        return contactos == null ? List.of()
            : contactos.stream().map(c -> new ContactMethodDto(c.getValor(), c.getTipo())).toList();
    }

    private UUID eventId(EventsTypeEnum tipo, Long idDestinatarioOrigen, Long referenciaEvento, String... partes) {
        String base = (referenciaEvento != null ? referenciaEvento + "|" : "") + unir(partes);
        return EventIdGenerator.generar(ORIGEN, tipo, idDestinatarioOrigen, base);
    }

    private String unir(String... partes) {
        return Arrays.stream(partes)
            .map(parte -> parte == null ? "" : parte)
            .collect(Collectors.joining("|"));
    }
}
