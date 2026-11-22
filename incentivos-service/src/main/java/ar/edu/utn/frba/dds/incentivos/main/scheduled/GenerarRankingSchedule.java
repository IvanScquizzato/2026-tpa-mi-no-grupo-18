package ar.edu.utn.frba.dds.incentivos.main.scheduled;

import ar.edu.utn.frba.dds.incentivos.main.services.RankingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;

@Slf4j
public class GenerarRankingSchedule {
  private final RankingService rankingService;

  public GenerarRankingSchedule(RankingService rankingService) {
    this.rankingService = rankingService;
  }

  @Scheduled(cron = "* * * 1 * ?")
  public void reiniciarMisionesMensuales(){
    log.info("[Flujo 8] [Scheduler] Iniciando cálculo programado del ranking mensual de Personas Donantes.");
    this.rankingService.generarRanking();
  }
}
