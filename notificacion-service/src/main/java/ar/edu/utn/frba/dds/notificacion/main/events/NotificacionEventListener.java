package ar.edu.utn.frba.dds.notificacion.main.events;

import ar.edu.utn.frba.dds.common.messaging.ContactMethodDto;
import ar.edu.utn.frba.dds.common.messaging.EventsTypeEnum;
import ar.edu.utn.frba.dds.common.messaging.NotificationDto;
import ar.edu.utn.frba.dds.notificacion.main.services.NotificacionService;
import ar.edu.utn.frba.dds.notificacion.main.services.dtos.MedioDeContactoDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotificacionEventListener {

    private static final Logger log = LoggerFactory.getLogger(NotificacionEventListener.class);
    private final NotificacionService notificacionService;

    public NotificacionEventListener(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    @RabbitListener(queues = {"${donatrack.events.queues.notificacion.critica}", "${donatrack.events.queues.notificacion.general}", "${donatrack.events.queues.notificacion.bulk}"})
    public void handleNotificacionEvent(NotificationDto notificationDto, @Header(AmqpHeaders.CONSUMER_QUEUE) String severity) {
        // Acá se puede loguear algo que dé info como la severity
        log.info("Enviando la notificación de la queue {}", severity);
        try {
            if (notificationDto.eventsTypeEnum() != null) dispatchNotificacion(notificationDto);
            throw new Exception("Se envió un evento nulo");
        } catch (Exception e) {
            // se puede mover el transactional outbox aquí
            log.error("Error enviando la notificación con id: {} de tipo {} en la cola {}", notificationDto.eventId(), notificationDto.eventsTypeEnum(), severity);
            throw new RuntimeException(e);
        }
    }

    public void dispatchNotificacion(NotificationDto request) {
        switch (request.eventsTypeEnum()) {
            case EventsTypeEnum.ENTREGA_EXITO:
            case EventsTypeEnum.ENTREGA_FALLIDA:
            case EventsTypeEnum.INICIO_RUTA:
                notificacionService.notifyTruckRoute(request.name(), mapContactsMethod(request.contacts()), request.eventsTypeEnum());
                break;
            case EventsTypeEnum.CATEGORIA_COMPLETADA:
            case EventsTypeEnum.MISION_COMPLETADA:
                String message = (request.eventsTypeEnum() == EventsTypeEnum.MISION_COMPLETADA) ? "misión" : "categoría";
                notificacionService.enviarNotificacionGeneral(request.name(), mapContactsMethod(request.contacts()), "Felicitaciones, " + request.name() + ", por haber completado la " + message);
        switch (tipoEvento) {
            case "INACTIVIDAD":
                notificacionService.notificarInactividad(
                        request.getIdDestinatarioOrigen(),
                        request.getTipoDestinatario(),
                        request.getNombre(),
                        request.getContactos());
                break;
            case EventsTypeEnum.INACTIVIDAD:
                notificacionService.notificarInactividad(request.name(), mapContactsMethod(request.contacts()));
                break;
            case EventsTypeEnum.ASIGNACION_ENTIDAD:
                notificacionService.notificarAsignacionEntidad(
                        request.getIdDestinatarioOrigen(),
                        request.getNombre(),
                        request.getContactos(),
                        request.getDetalleDonacion());
                        request.name(), mapContactsMethod(request.contacts()), request.donationDetail());
                break;
            case EventsTypeEnum.ASIGNACION_DONANTE:
                notificacionService.notificarAsignacionDonante(
                        request.name(), mapContactsMethod(request.contacts()), request.donationDetail(), request.entityName());
                        request.getIdDestinatarioOrigen(),
                        request.getTipoDestinatario(),
                        request.getNombre(),
                        request.getContactos(),
                        request.getDetalleDonacion(),
                        request.getNombreEntidad());
                break;
            case EventsTypeEnum.GENERAL:
                notificacionService.enviarNotificacionGeneral(
                        request.getIdDestinatarioOrigen(),
                        request.getTipoDestinatario(),
                        request.getNombre(),
                        request.getContactos(),
                        request.getMensaje());
                break;
            default:
                log.warn("Tipo de evento desconocido: {}", request.eventsTypeEnum());
        }
    }

    public List<MedioDeContactoDto> mapContactsMethod(List<ContactMethodDto> contacts) {
        if (contacts != null) return contacts.stream().map(z -> new MedioDeContactoDto(z.value(), z.type())).toList();
        return List.of();
    }
}
