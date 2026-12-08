package ar.edu.utn.frba.dds.notificacion.main.events;

import ar.edu.utn.frba.dds.common.messaging.ContactMethodDto;
import ar.edu.utn.frba.dds.common.messaging.EventsTypeEnum;
import ar.edu.utn.frba.dds.common.messaging.NotificationDto;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.destinatario.TipoDestinatario;
import ar.edu.utn.frba.dds.notificacion.main.services.NotificacionMessageBuilder;
import ar.edu.utn.frba.dds.notificacion.main.services.NotificacionService;
import ar.edu.utn.frba.dds.notificacion.main.services.dtos.MedioDeContactoDto;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

@Component
public class NotificacionEventListener {

    private static final Logger log = LoggerFactory.getLogger(NotificacionEventListener.class);
    private final NotificacionService notificacionService;
    private final NotificacionMessageBuilder messageBuilder;
    private final NotificacionReintentoPublisher reintentoPublisher;
    private final int maxIntentos;

    public NotificacionEventListener(NotificacionService notificacionService,
                                     NotificacionMessageBuilder messageBuilder,
                                     NotificacionReintentoPublisher reintentoPublisher,
                                     @Value("${donatrack.events.retry.max-intentos:3}") int maxIntentos) {
        this.notificacionService = notificacionService;
        this.messageBuilder = messageBuilder;
        this.reintentoPublisher = reintentoPublisher;
        this.maxIntentos = maxIntentos;
    }

    @RabbitListener(
        queues = {"${donatrack.events.queues.notificacion.critica}", "${donatrack.events.queues.notificacion.general}", "${donatrack.events.queues.notificacion.bulk}"},
        containerFactory = "notificacionRabbitListenerContainerFactory")
    @PreAuthorize("hasAnyRole('DONACIONES_SERVICE', 'LOGISTICA_SERVICE', 'INCENTIVOS_SERVICE')")
    public void handleNotificacionEvent(NotificationDto notificationDto, Message message,
                                         @Header(AmqpHeaders.CONSUMER_QUEUE) String severity) {
        log.info("[RabbitMQ] Evento recibido en queue {}: eventId={}, tipo={}, destinatario='{}', idDestinatarioOrigen={}.",
                severity, notificationDto.eventId(), notificationDto.eventsTypeEnum(), notificationDto.name(), notificationDto.idDestinatarioOrigen());
        if (notificationDto.eventsTypeEnum() == null) {
            log.error("[Flujo Resiliencia] [RabbitMQ] Evento sin tipo rechazado sin reencolar: eventId={}, queue={}.", notificationDto.eventId(), severity);
            throw new AmqpRejectAndDontRequeueException("Se recibió un evento sin tipo");
        }
        try {
            dispatchNotificacion(notificationDto);
        } catch (Exception e) {
            int intentos = NotificacionReintentoPolicy.intentosDesdeHeader(message);
            int siguienteIntento = intentos + 1;
            if (NotificacionReintentoPolicy.debeParkear(siguienteIntento, maxIntentos)) {
                log.error("[Flujo Resiliencia] [RabbitMQ] Se agotaron los intentos ({} de {}): el mensaje se rechaza para que el broker lo derive a la DLQ. eventId={}, tipo={}, queue={}: {}",
                        siguienteIntento, maxIntentos, notificationDto.eventId(), notificationDto.eventsTypeEnum(), severity, e.getMessage());
                throw new AmqpRejectAndDontRequeueException("Falló el envío de la notificación " + notificationDto.eventId(), e);
            }
            reintentoPublisher.reintentar(message, siguienteIntento);
            log.warn("[Flujo Resiliencia] [RabbitMQ] Error procesando notificación (reprogramado para retry {} de {}): eventId={}, tipo={}, queue={}: {}",
                    siguienteIntento, maxIntentos, notificationDto.eventId(), notificationDto.eventsTypeEnum(), severity, e.getMessage(), e);
        }
    }

    public void dispatchNotificacion(NotificationDto request) {
        String mensaje = messageBuilder.construirMensaje(request);
        TipoDestinatario tipo = parseTipoDestinatario(request.tipoDestinatario());
        Long idDestinatario = request.idDestinatarioOrigen();

        switch (request.eventsTypeEnum()) {
            case EventsTypeEnum.INACTIVIDAD:
                notificacionService.notificarInactividad(request.eventId(), idDestinatario, tipo, request.name(), mapContactsMethod(request.contacts()));
                break;
            case EventsTypeEnum.ASIGNACION_ENTIDAD:
                log.info("[Flujo 4] [Notificacion-Listener] Despachando evento ASIGNACION_ENTIDAD (eventId={}) para entidad '{}' (idDestinatario={}).",
                        request.eventId(), request.name(), idDestinatario);
                notificacionService.notificarAsignacionEntidad(
                        request.eventId(), idDestinatario, request.name(), mapContactsMethod(request.contacts()), request.donationDetail());
                break;
            case EventsTypeEnum.ASIGNACION_DONANTE:
                log.info("[Flujo 4] [Notificacion-Listener] Despachando evento ASIGNACION_DONANTE (eventId={}) para donante '{}' (idDestinatario={}, entidad='{}').",
                        request.eventId(), request.name(), idDestinatario, request.entityName());
                notificacionService.notificarAsignacionDonante(
                        request.eventId(), idDestinatario, tipo, request.name(), mapContactsMethod(request.contacts()),
                        request.donationDetail(), request.entityName());
                break;
            case EventsTypeEnum.ENTREGA_FALLIDA:
                log.info("[Flujo Error 3] [Notificacion-Listener] Despachando evento ENTREGA_FALLIDA (eventId={}) para '{}' (tipo={}, idDestinatario={}, entidad='{}', motivo='{}').",
                        request.eventId(), request.name(), tipo, idDestinatario, request.entityName(), request.motivoFalla());
                notificacionService.enviarNotificacionGeneral(
                        request.eventId(), idDestinatario, tipo, request.name(), mapContactsMethod(request.contacts()), mensaje);
                if (tipo == TipoDestinatario.ENTIDAD) {
                    log.info("[Flujo Error 3] [Notificacion-Listener] Disparando alerta de incidente ENTREGA_FALLIDA a todos los Administradores (entidad='{}', motivo='{}').",
                            request.entityName(), request.motivoFalla());
                    notificacionService.notificarAdministradores(request.eventId(), "ALERTA ADMIN: " + mensaje);
                }
                break;
            case EventsTypeEnum.CATEGORIA_COMPLETADA:
            case EventsTypeEnum.MISION_COMPLETADA:
                if (request.eventsTypeEnum() == EventsTypeEnum.CATEGORIA_COMPLETADA
                        || request.eventsTypeEnum() == EventsTypeEnum.MISION_COMPLETADA) {
                    log.info("[Flujo 8] [Notificacion-Listener] Despachando evento {} (eventId={}) para '{}' (tipo={}, idDestinatario={}).",
                            request.eventsTypeEnum(), request.eventId(), request.name(), tipo, idDestinatario);
                }
            case EventsTypeEnum.INICIO_RUTA:
                if (request.eventsTypeEnum() == EventsTypeEnum.INICIO_RUTA) {
                    log.info("[Flujo 5] [Notificacion-Listener] Despachando evento INICIO_RUTA (eventId={}) para '{}' (tipo={}, urlSeguimiento='{}').",
                            request.eventId(), request.name(), tipo, request.urlSeguimiento());
                }
            case EventsTypeEnum.ENTREGA_EXITO:
                if (request.eventsTypeEnum() == EventsTypeEnum.ENTREGA_EXITO) {
                    log.info("[Flujo 6] [Notificacion-Listener] Despachando evento ENTREGA_EXITO (eventId={}) para '{}' (tipo={}, entidad='{}', detalle='{}').",
                            request.eventId(), request.name(), tipo, request.entityName(), request.donationDetail());
                }
            case EventsTypeEnum.GENERAL:
            default:
                notificacionService.enviarNotificacionGeneral(
                        request.eventId(), idDestinatario, tipo, request.name(), mapContactsMethod(request.contacts()), mensaje);
                break;
        }
    }

    private TipoDestinatario parseTipoDestinatario(String tipoStr) {
        if (tipoStr == null || tipoStr.isBlank()) {
            return TipoDestinatario.PERSONA_FISICA;
        }
        try {
            return TipoDestinatario.valueOf(tipoStr.toUpperCase());
        } catch (Exception e) {
            return TipoDestinatario.PERSONA_FISICA;
        }
    }

    public List<MedioDeContactoDto> mapContactsMethod(List<ContactMethodDto> contacts) {
        if (contacts != null) return contacts.stream().map(z -> new MedioDeContactoDto(z.value(), z.type())).toList();
        return List.of();
    }
}
