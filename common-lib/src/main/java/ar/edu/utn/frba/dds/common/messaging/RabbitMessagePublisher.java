package ar.edu.utn.frba.dds.common.messaging;

import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
@ConditionalOnProperty(name = "donatrack.events.exchange")
public class RabbitMessagePublisher implements MessagePublisher {
    private static final org.slf4j.Logger log = LoggerFactory.getLogger(RabbitMessagePublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final GeneradorAccessTokenServicios generadorAccessTokenServicios;

    public RabbitMessagePublisher(RabbitTemplate rabbitTemplate, @Value("${donatrack.events.exchange:eventos}") String exchange, GeneradorAccessTokenServicios generadorAccessTokenServicios) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
      this.generadorAccessTokenServicios = generadorAccessTokenServicios;
    }

    public void notifyUser(String severity, NotificationDto notificacion) {
        String routingKey = solve(severity);
        try {
            publish(routingKey,notificacion);
        } catch (Exception e) {
            log.error("[Flujo Resiliencia] [RabbitMQ] Falló la publicación de notificación eventId={} (severidad={}, routingKey='{}'): {}",
                    notificacion.eventId(), severity, routingKey, e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void publish(String routingKey, Object dto) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    try {
                        doPublish(routingKey, dto);
                    } catch (Exception e) {
                        log.error("[Flujo Resiliencia] [RabbitMQ] Falló la publicación diferida en exchange='{}', routingKey='{}': {}",
                                exchange, routingKey, e.getMessage(), e);
                    }
                }
            });
            log.debug("[Flujo Resiliencia] [RabbitMQ] Publicación diferida hasta el commit de la transacción (exchange='{}', routingKey='{}').",
                    exchange, routingKey);
            return;
        }
        doPublish(routingKey, dto);
    }

    @Override
    public void publishNow(String routingKey, Object dto) {
        doPublish(routingKey, dto);
    }

    private void doPublish(String routingKey, Object dto) {
        long inicioMs = System.currentTimeMillis();
        try {
            this.rabbitTemplate.convertAndSend(this.exchange, routingKey, dto, message ->{
                message.getMessageProperties().setHeader("Authorization", "Bearer " + generadorAccessTokenServicios.generarAccessToken());
                return message;
            });
            log.debug("[Flujo Resiliencia] [RabbitMQ] Mensaje encolado en exchange='{}', routingKey='{}' (payload={}) en {} ms.",
                    this.exchange, routingKey, dto != null ? dto.getClass().getSimpleName() : "null",
                    System.currentTimeMillis() - inicioMs);
        } catch (Exception e) {
            log.error("[Flujo Resiliencia] [RabbitMQ] Error al publicar en exchange='{}', routingKey='{}' ({} ms): {}",
                    this.exchange, routingKey, System.currentTimeMillis() - inicioMs, e.getMessage(), e);
            throw e;
        }
    }

    private String solve(String severity) {
        return switch (severity.trim().toUpperCase()) {
            case "CRITICA" -> "notificacion.critica";
            case "GENERAL" -> "notificacion.general";
            case "BULK" -> "notificacion.bulk";
            default -> throw new IllegalArgumentException("severity desconocido: " + severity);
        };
    }
}
