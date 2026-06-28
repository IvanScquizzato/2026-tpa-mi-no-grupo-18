package ar.edu.utn.frba.dds.logistica.main.events;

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

    public InicioRutaEventPublisher(
      RabbitTemplate rabbitTemplate,
      @Value("${donatrack.events.exchange}") String exchange,
      @Value("${donatrack.events.routing-keys.inicio-ruta}") String routingKey
    ) {
      this.rabbitTemplate = rabbitTemplate;
      this.exchange = exchange;
      this.routingKey = routingKey;
    }

    public void publicarInicioRuta() { // Agregar parametros
        // convertir a DTO de salida
        try {
                                            // Estos dos parámetros son nuestro topic
            this.rabbitTemplate.convertAndSend(this.exchange, this.routingKey); // agregar mensaje
            log.info("Evento de Inicio de Ruta publicado");
        } catch (Exception e) {
            log.error("Error publicando evento de Inicio de Ruta"); // agregar info de ruta para stacktrace
            throw new RuntimeException(e);
        }
    }
}
