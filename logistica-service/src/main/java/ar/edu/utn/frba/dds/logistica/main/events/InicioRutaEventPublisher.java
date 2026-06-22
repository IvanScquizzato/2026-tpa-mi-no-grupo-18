package ar.edu.utn.frba.dds.donaciones.main.events;

import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class InicioRutaEventPublisher {

    private static final org.slf4j.Logger log = LoggerFactory.getLogger(InicioRutaEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public InicioRutaEventPublisher(RabbitTemplate rabbitTemplate, @Value("${donatrack.events.exchange}") String exchange, @Value("${donatrack.events.routing-keys.inicio-ruta}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }
}
