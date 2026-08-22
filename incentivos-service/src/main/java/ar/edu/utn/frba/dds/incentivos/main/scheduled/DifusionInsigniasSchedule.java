package ar.edu.utn.frba.dds.incentivos.main.scheduled;

import ar.edu.utn.frba.dds.incentivos.main.services.DifusionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DifusionInsigniasSchedule {
  @Autowired
  private DifusionService difusionService;

  @Scheduled(fixedDelay = 60000)
  public void difundirInsigniasPendientes(){
    difusionService.tratarPendientes();
  }
}
