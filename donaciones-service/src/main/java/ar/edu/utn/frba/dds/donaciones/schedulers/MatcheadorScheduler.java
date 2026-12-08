package ar.edu.utn.frba.dds.donaciones.schedulers;

import ar.edu.utn.frba.dds.donaciones.main.services.DonacionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MatcheadorScheduler {
  private final DonacionService donacionService;

  public MatcheadorScheduler(DonacionService donacionService) {
    this.donacionService = donacionService;
  }

  //@Scheduled (cron = "0 0 3 * * *")
  @Scheduled (cron = "0 * * * * *")
  public void evaluarMatcheo(){
    long inicioMs = System.currentTimeMillis();
    log.info("[Flujo 4] [Scheduler] Ejecución programada de matchmaking iniciada.");
    try {
      donacionService.realizarMatcheoDonaciones();
      log.info("[Flujo 4] [Scheduler] Ejecución programada de matchmaking finalizada en {} ms.",
          System.currentTimeMillis() - inicioMs);
    } catch (Exception e) {
      log.error("[Flujo 4] [Scheduler] Error durante la ejecución programada de matchmaking: {}", e.getMessage(), e);
      throw e;
    }
  }
}
