package ar.edu.utn.frba.dds.notificacion.main.schedulers;

import ar.edu.utn.frba.dds.notificacion.main.services.NotificacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Reprocesa las entregas por contacto que quedaron en ERROR por un fallo de canal
 * (SMTP, Twilio, etc.) con backoff y máximo de intentos.
 */
@Component
public class NotificacionErrorScheduler {

  private static final Logger log = LoggerFactory.getLogger(NotificacionErrorScheduler.class);

  private final NotificacionService notificacionService;

  public NotificacionErrorScheduler(NotificacionService notificacionService) {
    this.notificacionService = notificacionService;
  }

  @Scheduled(fixedDelayString = "${donatrack.events.scheduler.fixed-delay-ms:60000}")
  public void reintentarErrores() {
    int reintentados = notificacionService.reintentarErrores();
    if (reintentados > 0) {
      log.info("[Flujo Resiliencia] [Scheduler] Ciclo finalizado: {} entrega(s) reintentada(s).", reintentados);
    }
  }
}
