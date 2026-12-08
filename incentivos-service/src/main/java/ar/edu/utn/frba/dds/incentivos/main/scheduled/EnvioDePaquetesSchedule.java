package ar.edu.utn.frba.dds.incentivos.main.scheduled;

import ar.edu.utn.frba.dds.incentivos.main.services.PaqueteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EnvioDePaquetesSchedule {

  @Autowired
  private PaqueteService paqueteService;
  
  @Scheduled(fixedDelay = 60000)
  public void enviarPedidos(){
    log.debug("[Flujo 8] [Flujo Resiliencia] [Outbox-Scheduler] Ejecutando ciclo periódico de reintento/recuperación de paquetes pendientes en outbox.");
    paqueteService.enviarPaquetes();
  }

}
