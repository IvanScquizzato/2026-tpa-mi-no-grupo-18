package ar.edu.utn.frba.dds.incentivos.main.events;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.common.messaging.IncentivoActualizadoEvent;
import ar.edu.utn.frba.dds.common.messaging.MessagePublisher;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Publica la señal de actualización de incentivos para la sesión de la persona donante.
 *
 * <p>El evento es independiente de los medios de contacto: solo lleva identificadores y
 * motivo, y se omite únicamente cuando el donante no tiene {@code idUsuarioAuth} (no hay
 * sesión a la que entregarlo). La publicación posterior al commit evita avisar de cambios
 * que terminaron revertidos.</p>
 */
@Component
public class IncentivoActualizadoPublisher {

  public static final String MOTIVO_DONACION_REGISTRADA = "DONACION_REGISTRADA";
  public static final String MOTIVO_DONACION_RECIBIDA = "DONACION_RECIBIDA";
  public static final String MOTIVO_MISION_REINICIADA = "MISION_REINICIADA";

  private static final Logger log = LoggerFactory.getLogger(IncentivoActualizadoPublisher.class);

  private final MessagePublisher messagePublisher;
  private final String routingKey;

  public IncentivoActualizadoPublisher(
      MessagePublisher messagePublisher,
      @Value("${donatrack.events.routing-keys.incentivos.actualizado:incentivos.actualizado}")
      String routingKey) {
    this.messagePublisher = messagePublisher;
    this.routingKey = routingKey;
  }

  /**
   * Registra la publicación para cuando la transacción actual confirme. Sin transacción
   * activa publica en el momento, para que el comportamiento sea explícito y testeable.
   */
  public void publicarDespuesDelCommit(Donante donante, String motivo) {
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
        @Override
        public void afterCommit() {
          publicar(donante, motivo);
        }
      });
      return;
    }
    publicar(donante, motivo);
  }

  public void publicar(Donante donante, String motivo) {
    if (donante == null || donante.getIdUsuarioAuth() == null) {
      return;
    }

    IncentivoActualizadoEvent evento = new IncentivoActualizadoEvent(
        donante.getIdUsuarioAuth(),
        donante.getIdDonanteDonacionesService(),
        motivo,
        AppClock.now());

    try {
      messagePublisher.publishNow(routingKey, evento);
    } catch (Exception e) {
      // La actualización en vivo es best-effort: no debe romper la operación de negocio
      // ni dejar una transacción ya confirmada como si hubiera fallado.
      log.warn(
          "No se pudo publicar la actualización de incentivos del donante {} con motivo {}: {}",
          donante.getIdDonanteDonacionesService(),
          motivo,
          e.getMessage());
    }
  }
}
