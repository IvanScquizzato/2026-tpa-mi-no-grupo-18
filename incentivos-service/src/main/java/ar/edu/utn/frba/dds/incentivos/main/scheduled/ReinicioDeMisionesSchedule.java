package ar.edu.utn.frba.dds.incentivos.main.scheduled;

import ar.edu.utn.frba.dds.incentivos.main.services.IncentivoService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReinicioDeMisionesSchedule {
  private final IncentivoService incentivoService;

  public ReinicioDeMisionesSchedule(IncentivoService incentivoService) {
    this.incentivoService = incentivoService;
  }

  @Scheduled(cron = "* * * 1 * ?") // corresponde al 1 a las 00:00
  public void reiniciarMisionesMensuales(){
    incentivoService.reiniciarMisionesMensuales();
  }
}
