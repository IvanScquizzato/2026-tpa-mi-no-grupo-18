package ar.edu.utn.frba.dds.front_end_app.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Topología propia del frontend sobre el exchange común de eventos.
 *
 * <p>Declara una cola exclusiva para las actualizaciones de incentivos; la cola de
 * {@code notificacion-service} no se toca. El nombre de la cola y la routing key vienen de
 * {@code donatrack.events.*}, igual que en los demás servicios.</p>
 */
@Configuration("incentivosActualizacionRabbitMQConfig")
public class RabbitMQConfig {

  @Bean
  public Queue incentivosActualizacionQueue(
      @Value("${donatrack.events.queues.incentivos.actualizacion}") String name) {
    return new Queue(name, true);
  }

  @Bean
  public Binding incentivosActualizacionBinding(
      Queue incentivosActualizacionQueue,
      DirectExchange eventosExchange,
      @Value("${donatrack.events.routing-keys.incentivos.actualizado}") String routingKey) {
    return BindingBuilder.bind(incentivosActualizacionQueue)
        .to(eventosExchange)
        .with(routingKey);
  }
}
