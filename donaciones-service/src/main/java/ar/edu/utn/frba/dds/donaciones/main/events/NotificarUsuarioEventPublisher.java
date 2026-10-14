package ar.edu.utn.frba.dds.donaciones.main.events;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class NotificarUsuarioEventPublisher {
    private static final org.slf4j.Logger log = LoggerFactory.getLogger(NotificarUsuarioEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public NotificarUsuarioEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${donatrack.events.exchange}")String exchange,
            @Value("${donatrack.events.routing-keys.notificacion.general}") String routingKey
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    public void publicarNotificacion(MedioDeContacto medioDeContacto, String mensaje) {
        NotificacionEventDto dto = new NotificacionEventDto(medioDeContacto, mensaje);
        try {
            this.rabbitTemplate.convertAndSend(this.exchange, this.routingKey, dto);
        } catch (Exception e) {
            log.error("Error publicando el evento de Notificación");
            throw new RuntimeException(e);
        }
    }
}
