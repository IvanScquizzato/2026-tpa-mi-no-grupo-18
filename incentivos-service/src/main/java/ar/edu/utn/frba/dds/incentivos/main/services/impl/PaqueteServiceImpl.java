package ar.edu.utn.frba.dds.incentivos.main.services.impl;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.EnrutadorDePaquetes;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.Paquete;
import ar.edu.utn.frba.dds.incentivos.main.repositories.PaqueteRepository;
import ar.edu.utn.frba.dds.incentivos.main.services.PaqueteService;
import java.util.Comparator;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class PaqueteServiceImpl implements PaqueteService {

  private final PaqueteRepository repository;
  private final EnrutadorDePaquetes enrutador;

  public PaqueteServiceImpl(PaqueteRepository repository, EnrutadorDePaquetes enrutadorDePaquetes) {
    this.repository = repository;
    this.enrutador = enrutadorDePaquetes;
  }

  @Override
  @Transactional
  public void enviarPaquetes() {
    List<Paquete> paquetes = repository.findByFueEnviadoFalse().stream()
        .filter(Paquete::puedeReintentarse)
        .sorted(Comparator.comparing(Paquete::getFechaDeCreacion))
        .toList();
    if (paquetes.isEmpty()) {
      log.debug("[Flujo 8] [Outbox] Sin paquetes pendientes de envío (notificaciones / difusión social).");
      return;
    }
    log.info("[Flujo 8] [Outbox] Procesando {} paquete(s) pendiente(s) de envío.", paquetes.size());
    int enviados = 0;
    int fallidos = 0;
    for (Paquete paquete : paquetes) {
      try{
        enrutador.enviar(paquete);
        paquete.marcarComoEnviado();
        repository.save(paquete);
        enviados++;
      }
      catch (Exception e){
        // El adapter ya registró el intento fallido; persistimos para que no se pierda
        // y NO marcamos el paquete como enviado. Se reintenta en el próximo ciclo.
        repository.save(paquete);
        fallidos++;
        log.warn("[Flujo 8] [Flujo Resiliencia] [Outbox] Error al despachar paquete tipo={}: {}",
            paquete.getClass().getSimpleName(), e.getMessage());
      }
    }
    log.info("[Flujo 8] [Outbox] Lote finalizado: enviados={}, fallidos={}.", enviados, fallidos);
  }

  @Override
  @Transactional
  public void guardarPaquete(Paquete paquete) {
    repository.save(paquete);
    log.debug("[Flujo 8] [Outbox] Paquete guardado para envío diferido: tipo={}.",
        paquete != null ? paquete.getClass().getSimpleName() : "null");
  }
}
