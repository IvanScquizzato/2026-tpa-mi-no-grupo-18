package ar.edu.utn.frba.dds.notificacion.main.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Republica un mensaje que falló por una causa transitoria en la retry queue,
 * preservando el cuerpo y agregando el header {@code x-retry-count}.
 *
 * <p>El mensaje original se ackea cuando el listener retorna normalmente; la copia
 * espera el TTL de la retry queue y vuelve a la cola principal. Los mensajes que no
 * pueden procesarse (poison, token inválido) no pasan por acá: el broker los deriva
 * directo a la DLQ.</p>
 */
@Component
public class NotificacionReintentoPublisher {

  public static final String HEADER_INTENTOS = "x-retry-count";

  private static final Logger log = LoggerFactory.getLogger(NotificacionReintentoPublisher.class);

  private final RabbitTemplate rabbitTemplate;
  private final String retryExchange;

  public NotificacionReintentoPublisher(
      RabbitTemplate rabbitTemplate,
      @Value("${donatrack.events.retry.exchange:notificaciones.retry.exchange}") String retryExchange) {
    this.rabbitTemplate = rabbitTemplate;
    this.retryExchange = retryExchange;
  }

  public String reintentar(Message message, int intento) {
    String queue = message.getMessageProperties() != null
        ? message.getMessageProperties().getConsumerQueue()
        : null;
    String routingKey = (queue != null && !queue.isBlank() ? queue : "notificacion.general") + ".retry";

    message.getMessageProperties().setHeader(HEADER_INTENTOS, intento);
    rabbitTemplate.send(retryExchange, routingKey, message);
    log.warn("[Flujo Resiliencia] [Retry] Mensaje reprogramado en exchange='{}', routingKey='{}' (intento={}).",
        retryExchange, routingKey, intento);
    return routingKey;
  }
}
