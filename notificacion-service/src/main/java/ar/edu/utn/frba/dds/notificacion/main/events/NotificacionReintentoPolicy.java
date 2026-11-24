package ar.edu.utn.frba.dds.notificacion.main.events;

import org.springframework.amqp.core.Message;

/**
 * Política de reintento basada en el header {@code x-retry-count} que agrega
 * {@link NotificacionReintentoPublisher} al reprogramar el mensaje.
 */
public final class NotificacionReintentoPolicy {

  private NotificacionReintentoPolicy() {
  }

  public static int intentosDesdeHeader(Message message) {
    if (message == null || message.getMessageProperties() == null) {
      return 0;
    }
    Object header = message.getMessageProperties().getHeaders().get(NotificacionReintentoPublisher.HEADER_INTENTOS);
    return header instanceof Number numero ? numero.intValue() : 0;
  }

  public static boolean debeParkear(int intentos, int maxIntentos) {
    return intentos >= maxIntentos;
  }
}
