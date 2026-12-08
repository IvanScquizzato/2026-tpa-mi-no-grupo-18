package ar.edu.utn.frba.dds.incentivos.main.services.impl;

import ar.edu.utn.frba.dds.incentivos.main.dtos.InsigniaObtenidaRequest;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.observer.generadores.generadoresMisionCompletada.GeneradorPaqueteDonanteMisionCompletadaN8N;
import ar.edu.utn.frba.dds.incentivos.main.services.DifusionService;
import ar.edu.utn.frba.dds.incentivos.main.services.PaqueteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class DifusionServiceImpl implements DifusionService {
  private final PaqueteService paqueteService;
  private final GeneradorPaqueteDonanteMisionCompletadaN8N generadorPaqueteDonanteMisionCompletadaN8N;

  public DifusionServiceImpl(PaqueteService paqueteService, GeneradorPaqueteDonanteMisionCompletadaN8N generadorPaqueteDonanteMisionCompletadaN8N) {
    this.paqueteService = paqueteService;
    this.generadorPaqueteDonanteMisionCompletadaN8N = generadorPaqueteDonanteMisionCompletadaN8N;
  }

  // Ciclo de vida del mensaje de obtencion de insignia
  public void difundirMensajeObtencionInsignia(InsigniaObtenidaRequest insigniaObtenida) {
    log.info("[Flujo 8] Encolando difusión en red social (n8n) por obtención de insignia: usuario='{}', insignia='{}', tipoMision='{}'.",
        insigniaObtenida.nombreUsuario(), insigniaObtenida.nombreInsignia(), insigniaObtenida.tipoMision());
    paqueteService.guardarPaquete(generadorPaqueteDonanteMisionCompletadaN8N.generarPaqueteParaService(insigniaObtenida.nombreUsuario(),insigniaObtenida.nombreInsignia(),insigniaObtenida.tipoMision()));
  }
}
