package ar.edu.utn.frba.dds.common.messaging;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

class RabbitMessagePublisherTest {

  private RabbitTemplate rabbitTemplate;
  private RabbitMessagePublisher publisher;

  @BeforeEach
  void setUp() {
    rabbitTemplate = mock(RabbitTemplate.class);
    GeneradorAccessTokenServicios generador = mock(GeneradorAccessTokenServicios.class);
    when(generador.generarAccessToken()).thenReturn("token-de-servicio");
    publisher = new RabbitMessagePublisher(rabbitTemplate, "eventos", generador);
  }

  @AfterEach
  void tearDown() {
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      TransactionSynchronizationManager.clearSynchronization();
    }
  }

  @Test
  @DisplayName("Con transacción activa, publica recién en afterCommit")
  void publicaDespuesDelCommit() {
    TransactionSynchronizationManager.initSynchronization();

    publisher.publish("notificacion.general", "payload");

    verify(rabbitTemplate, never())
        .convertAndSend(any(), any(), any(), any(MessagePostProcessor.class));

    TransactionSynchronizationManager.getSynchronizations()
        .forEach(TransactionSynchronization::afterCommit);

    verify(rabbitTemplate).convertAndSend(
        eq("eventos"), eq("notificacion.general"), eq("payload"), any(MessagePostProcessor.class));
  }

  @Test
  @DisplayName("Si la transacción hace rollback, no se publica nada")
  void rollbackNoPublica() {
    TransactionSynchronizationManager.initSynchronization();

    publisher.publish("notificacion.general", "payload");

    TransactionSynchronizationManager.getSynchronizations()
        .forEach(sincronizacion -> sincronizacion.afterCompletion(
            TransactionSynchronization.STATUS_ROLLED_BACK));

    verify(rabbitTemplate, never())
        .convertAndSend(any(), any(), any(), any(MessagePostProcessor.class));
  }

  @Test
  @DisplayName("Sin transacción activa, publica en el momento")
  void publicaSinTransaccion() {
    publisher.publish("notificacion.general", "payload");

    verify(rabbitTemplate).convertAndSend(
        eq("eventos"), eq("notificacion.general"), eq("payload"), any(MessagePostProcessor.class));
  }

  @Test
  @DisplayName("publishNow ignora la transacción y publica en el momento")
  void publishNowIgnoraLaTransaccion() {
    TransactionSynchronizationManager.initSynchronization();

    publisher.publishNow("notificacion.general", "payload");

    verify(rabbitTemplate).convertAndSend(
        eq("eventos"), eq("notificacion.general"), eq("payload"), any(MessagePostProcessor.class));
  }
}
