package ar.edu.utn.frba.dds.donaciones.schedulers;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.EstadoEventoPendiente;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.EventoPendiente;
import ar.edu.utn.frba.dds.donaciones.main.repositories.EventoPendienteRepository;
import ar.edu.utn.frba.dds.donaciones.main.services.OutboxService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OutboxDispatcher {
  private final EventoPendienteRepository eventoPendienteRepository;
  private final OutboxService outboxService;

  public OutboxDispatcher(EventoPendienteRepository eventoPendienteRepository,
                          OutboxService outboxService) {
    this.eventoPendienteRepository = eventoPendienteRepository;
    this.outboxService = outboxService;
  }

  @Scheduled(fixedDelayString = "${donatrack.outbox.scheduler.fixed-delay-ms:30000}")
  public void despachar() {
    List<EventoPendiente> pendientes = eventoPendienteRepository
        .findByEstadoOrderByCreadoEnAscIdAsc(EstadoEventoPendiente.PENDIENTE);
    if (pendientes.isEmpty()) {
      return;
    }

    log.info("[Outbox] Despachando {} evento(s) pendiente(s).", pendientes.size());
    for (EventoPendiente evento : pendientes) {
      try {
        outboxService.intentar(evento.getId());
      } catch (RuntimeException e) {
        log.error("[Outbox] Error al procesar el evento {}: {}",
            evento.getId(), e.getMessage(), e);
      }
    }
  }
}
