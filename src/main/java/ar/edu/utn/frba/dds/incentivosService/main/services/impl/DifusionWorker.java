package ar.edu.utn.frba.dds.incentivosService.main.services.impl;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.difusion.MensajeDifusion;
import ar.edu.utn.frba.dds.incentivosService.main.repositories.MensajeDifusionRepository;

import java.util.List;

import ar.edu.utn.frba.dds.incentivosService.main.services.DifusionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class DifusionWorker {

  @Autowired
  private MensajeDifusionRepository repository;

  @Autowired
  private DifusionService difusionService;

  @Scheduled(fixedDelay = 60000) // Ejecuta cada 60 segundos
  public void procesarMensajesPendientes() {
    List<MensajeDifusion> mensajesPendientes = repository.obtenerMensajesPendientes();

    if (!mensajesPendientes.isEmpty()) {
      System.out.println("[WORKER] Procesando " + mensajesPendientes.size() + " mensajes pendientes...");
      for (MensajeDifusion mensaje : mensajesPendientes) {
        difusionService.difundirMensajeObtencionInsignia(mensaje);
      }
    } else {
      System.out.println("[WORKER] No hay mensajes pendientes para procesar");
    }
  }
}
