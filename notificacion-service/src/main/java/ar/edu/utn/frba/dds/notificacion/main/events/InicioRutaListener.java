package ar.edu.utn.frba.dds.notificacion.main.events;

import ar.edu.utn.frba.dds.notificacion.main.events.dto.InicioRutaEvent;
import ar.edu.utn.frba.dds.notificacion.main.services.NotificacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class InicioRutaListener {

    private static final Logger log = LoggerFactory.getLogger(InicioRutaListener.class);
    private final NotificacionService notifiacionService;

    public InicioRutaListener(NotificacionService notifiacionService) {
        this.notifiacionService = notifiacionService;
    }

    @RabbitListener(queues = "${donatrack.events.queues.inicio-ruta}")
    public void onInicioRuta(InicioRutaEvent event) {
                            // TODO armar DTO
        //if (event == null || event.items() == null || event.items().isEmpty()) {
        //    log.warn("Inicio de ruta sin items, se ignora");
        //    return;
        //}
        log.info("Procesando inicio de ruta");
        // Definir mejor la estructura del evento de inicio de ruta, y qué va a contener
        // for (ItemInicioRuta item : event.items()) {
            // TODO evaluar logica de negocio de logistica service y notifiacion service
        // }
    }
}
