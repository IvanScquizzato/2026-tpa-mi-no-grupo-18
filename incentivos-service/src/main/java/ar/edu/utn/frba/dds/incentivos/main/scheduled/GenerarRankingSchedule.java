package ar.edu.utn.frba.dds.incentivos.main.scheduled;

import ar.edu.utn.frba.dds.incentivos.main.services.IncentivoService;
import ar.edu.utn.frba.dds.incentivos.main.services.RankingService;
import org.springframework.scheduling.annotation.Scheduled;

public class GenerarRankingSchedule {
  private final RankingService rankingService;

  public GenerarRankingSchedule(RankingService rankingService) {
    this.rankingService = rankingService;
  }

  @Scheduled(cron = "* * * 1 * ?")
  public void reiniciarMisionesMensuales(){
    this.rankingService.generarRanking();
  }
}
