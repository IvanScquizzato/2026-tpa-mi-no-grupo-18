package ar.edu.utn.frba.dds.notificacion.main.events;

import ar.edu.utn.frba.dds.notificacion.main.controllers.dtos.NotificacionRequestDto;
import ar.edu.utn.frba.dds.notificacion.main.services.NotificacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificacionEventListener {

    private static final Logger log = LoggerFactory.getLogger(NotificacionEventListener.class);
    private final NotificacionService notificacionService;

    public NotificacionEventListener(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    @RabbitListener(queues = "${donatrack.events.queues.notificacion}")
    public void handleNotificacionEvent(NotificacionRequestDto request) {
        String tipoEvento = request.getTipoEvento();

        switch (tipoEvento) {
            case "INACTIVIDAD":
                notificacionService.notificarInactividad(
                        request.getIdDestinatarioOrigen(),
                        request.getTipoDestinatario(),
                        request.getNombre(),
                        request.getContactos());
                break;
            case "ASIGNACION_ENTIDAD":
                notificacionService.notificarAsignacionEntidad(
                        request.getIdDestinatarioOrigen(),
                        request.getNombre(),
                        request.getContactos(),
                        request.getDetalleDonacion());
                break;
            case "ASIGNACION_DONANTE":
                notificacionService.notificarAsignacionDonante(
                        request.getIdDestinatarioOrigen(),
                        request.getTipoDestinatario(),
                        request.getNombre(),
                        request.getContactos(),
                        request.getDetalleDonacion(),
                        request.getNombreEntidad());
                break;
            case "GENERAL":
                notificacionService.enviarNotificacionGeneral(
                        request.getIdDestinatarioOrigen(),
                        request.getTipoDestinatario(),
                        request.getNombre(),
                        request.getContactos(),
                        request.getMensaje());
                break;
            default:
                System.err.println("Tipo de evento desconocido: " + tipoEvento);
        }
    }
}
