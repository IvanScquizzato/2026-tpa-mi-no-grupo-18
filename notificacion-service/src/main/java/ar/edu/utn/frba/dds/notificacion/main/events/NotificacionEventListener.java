package ar.edu.utn.frba.dds.notificacion.main.events;

import ar.edu.utn.frba.dds.notificacion.main.controllers.dtos.NotificacionRequestDto;
import ar.edu.utn.frba.dds.notificacion.main.services.NotificacionService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificacionEventListener {

    private final NotificacionService notificacionService;

    public NotificacionEventListener(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    @RabbitListener(queues = "${donatrack.events.notificaciones.queue}")
    public void handleNotificacionEvent(NotificacionRequestDto request) {
        String tipoEvento = request.getTipoEvento();

        switch (tipoEvento) {
            case "INACTIVIDAD":
                notificacionService.notificarInactividad(request.getNombre(), request.getContactos());
                break;
            case "ASIGNACION_ENTIDAD":
                notificacionService.notificarAsignacionEntidad(
                        request.getNombre(), request.getContactos(), request.getDetalleDonacion());
                break;
            case "ASIGNACION_DONANTE":
                notificacionService.notificarAsignacionDonante(
                        request.getNombre(), request.getContactos(), request.getDetalleDonacion(), request.getNombreEntidad());
                break;
            case "GENERAL":
                notificacionService.enviarNotificacionGeneral(
                        request.getNombre(), request.getContactos(), request.getMensaje());
                break;
            default:
                System.err.println("Tipo de evento desconocido: " + tipoEvento);
        }
    }
}
