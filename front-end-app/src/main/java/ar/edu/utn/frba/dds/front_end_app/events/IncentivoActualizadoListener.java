package ar.edu.utn.frba.dds.front_end_app.events;

import ar.edu.utn.frba.dds.common.messaging.IncentivoActualizadoEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

/**
 * Recibe la señal de incentivos publicada por {@code incentivos-service} y la reenvía por
 * WebSocket únicamente a la sesión de la persona donante destinataria.
 *
 * <p>La destination de usuario se resuelve contra el {@code Principal} de la sesión, que
 * {@code IdUsuarioAuthHandshakeHandler} construye con el {@code idUsuarioAuth}. El evento no
 * lleva estado: el navegador pide el fragmento SSR al endpoint de contenido.</p>
 */
@Component
public class IncentivoActualizadoListener {

  private static final Logger log = LoggerFactory.getLogger(IncentivoActualizadoListener.class);
  private static final String DESTINATION = "/queue/incentivos";

  private final SimpMessagingTemplate messagingTemplate;

  public IncentivoActualizadoListener(SimpMessagingTemplate messagingTemplate) {
    this.messagingTemplate = messagingTemplate;
  }

  @RabbitListener(queues = "${donatrack.events.queues.incentivos.actualizacion}")
  @PreAuthorize("hasRole('INCENTIVOS_SERVICE')")
  public void onIncentivoActualizado(IncentivoActualizadoEvent event) {
    if (event == null || event.idUsuarioAuth() == null) {
      log.warn("Evento de incentivos sin idUsuarioAuth, se descarta");
      return;
    }

    messagingTemplate.convertAndSendToUser(
        String.valueOf(event.idUsuarioAuth()),
        DESTINATION,
        event);
  }
}
