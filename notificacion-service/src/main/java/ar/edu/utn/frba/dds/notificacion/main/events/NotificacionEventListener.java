package ar.edu.utn.frba.dds.notificacion.main.events;

import ar.edu.utn.frba.dds.common.messaging.ContactMethodDto;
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
        try {
            dispatchNotificacion(notificationDto);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void dispatchNotificacion(NotificationDto request) {
        String tipoEvento = request.eventsTypeEnum().toString();

        switch (tipoEvento) {
            // TODO agregar el inicio de ruta, entrega completada, entrega fallida, mision completada, categoría completada

            case "INACTIVIDAD":
                notificacionService.notificarInactividad(request.name(), mapContactsMethod(request.contacts()));
                break;
            case "ASIGNACION_ENTIDAD":
                notificacionService.notificarAsignacionEntidad(
                        request.name(), mapContactsMethod(request.contacts()), request.donationDetail());
                break;
            case "ASIGNACION_DONANTE":
                notificacionService.notificarAsignacionDonante(
                        request.name(), mapContactsMethod(request.contacts()), request.donationDetail(), request.entityName());
                break;
            case "GENERAL":
                notificacionService.enviarNotificacionGeneral(
                        request.name(), mapContactsMethod(request.contacts()), request.message());
                break;
            default:
                System.err.println("Tipo de evento desconocido: " + tipoEvento);
        }
    }

    public List<MedioDeContactoDto> mapContactsMethod(List<ContactMethodDto> contacts) {
        if (contacts != null) return contacts.stream().map(z -> new MedioDeContactoDto(z.value(), z.type())).toList();
        return null;
    }
}
