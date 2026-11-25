package ar.edu.utn.frba.dds.logistica.main.services;

import ar.edu.utn.frba.dds.logistica.main.exceptions.ErrorPermanenteDeEntregaException;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.DestinoEvento;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.EstadoEventoPendiente;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.EventoPendiente;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.TipoEventoOutbox;
import ar.edu.utn.frba.dds.logistica.main.repositories.EventoPendienteRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import dev.morphia.Datastore;
import dev.morphia.transactions.MorphiaSession;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import java.util.function.Consumer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

@Slf4j
@Service
public class OutboxService {
  private static final int LONGITUD_MAXIMA_ERROR = 2000;

  private final Datastore datastore;
  private final EventoPendienteRepository eventoPendienteRepository;
  private final Clock clock;

  public OutboxService(
      Datastore datastore,
      EventoPendienteRepository eventoPendienteRepository,
      Clock clock) {
    this.datastore = datastore;
    this.eventoPendienteRepository = eventoPendienteRepository;
    this.clock = clock;
  }

  public String guardarConEvento(
      Consumer<MorphiaSession> trabajo,
      DestinoEvento destino,
      TipoEventoOutbox tipo,
      String payload) {
    EventoPendiente evento = new EventoPendiente();
    evento.setId(UUID.randomUUID().toString());
    evento.setDestino(destino);
    evento.setTipo(tipo);
    evento.setPayload(payload);
    evento.setEstado(EstadoEventoPendiente.PENDIENTE);
    evento.setCreadoEn(Instant.now(clock));

    // El trabajo solo debe hacer escrituras en Mongo. El envío remoto se
    // dispara después del commit, con intentar(eventoId).
    datastore.withTransaction(session -> {
      trabajo.accept(session);
      eventoPendienteRepository.guardar(evento, session);
      return null;
    });

    return evento.getId();
  }

  public void intentar(String eventoId) {
    EventoPendiente evento = eventoPendienteRepository.findById(eventoId).orElse(null);
    if (evento == null || evento.getEstado() != EstadoEventoPendiente.PENDIENTE) {
      return;
    }

    try {
      enviar(evento);
      evento.setEstado(EstadoEventoPendiente.ENTREGADO);
      evento.setUltimoError(null);
      log.info("[Outbox] Evento {} entregado.", eventoId);
    } catch (ErrorPermanenteDeEntregaException
             | HttpClientErrorException
             | JsonProcessingException e) {
      evento.setEstado(EstadoEventoPendiente.FALLIDO);
      evento.setUltimoError(recortar(e.getMessage()));
      log.error("[Outbox] Evento {} falló de forma permanente: {}", eventoId, e.getMessage());
    } catch (RuntimeException e) {
      evento.setEstado(EstadoEventoPendiente.PENDIENTE);
      evento.setUltimoError(recortar(e.getMessage()));
      log.warn("[Outbox] Evento {} queda pendiente: {}", eventoId, e.getMessage());
    }

    eventoPendienteRepository.guardar(evento);
  }

  protected void enviar(EventoPendiente evento) throws JsonProcessingException {
    if (evento.getTipo() == null) {
      throw new ErrorPermanenteDeEntregaException(
          "Evento sin tipo: " + evento.getId());
    }

    switch (evento.getTipo()) {
      default -> throw new ErrorPermanenteDeEntregaException(
          "Tipo de evento no soportado: " + evento.getTipo());
    }
  }

  private String recortar(String mensaje) {
    if (mensaje == null) {
      return null;
    }
    return mensaje.length() <= LONGITUD_MAXIMA_ERROR
        ? mensaje
        : mensaje.substring(0, LONGITUD_MAXIMA_ERROR);
  }
}
