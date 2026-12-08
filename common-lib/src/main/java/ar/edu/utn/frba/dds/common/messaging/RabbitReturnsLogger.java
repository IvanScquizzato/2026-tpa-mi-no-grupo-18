package ar.edu.utn.frba.dds.common.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate.ReturnsCallback;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Registra los mensajes que el broker no pudo rutear a ninguna cola.
 * Con {@code mandatory=true}, RabbitMQ devuelve el mensaje en lugar de descartarlo en silencio.
 */
@Component
@ConditionalOnProperty(name = "donatrack.events.exchange")
public class RabbitReturnsLogger implements ReturnsCallback {

  private static final Logger log = LoggerFactory.getLogger(RabbitReturnsLogger.class);

  @Override
  public void returnedMessage(ReturnedMessage returnedMessage) {
    if (returnedMessage == null) {
      log.error("[Flujo Resiliencia] [RabbitMQ] Mensaje no ruteable devuelto sin detalle.");
      return;
    }
    log.error("[Flujo Resiliencia] [RabbitMQ] Mensaje no ruteable: "
            + "exchange='{}', routingKey='{}', replyCode={}, replyText='{}'.",
        returnedMessage.getExchange(),
        returnedMessage.getRoutingKey(),
        returnedMessage.getReplyCode(),
        returnedMessage.getReplyText());
  }
}
