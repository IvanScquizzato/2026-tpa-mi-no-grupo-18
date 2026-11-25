package ar.edu.utn.frba.dds.logistica.schedulers;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.DestinoEvento;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.EstadoEventoPendiente;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.EventoPendiente;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.TipoEventoOutbox;
import ar.edu.utn.frba.dds.logistica.main.repositories.EventoPendienteRepository;
import ar.edu.utn.frba.dds.logistica.main.services.OutboxService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class OutboxDispatcherTest {
  private EventoPendienteRepository repository;
  private OutboxService outboxService;
  private OutboxDispatcher dispatcher;

  @BeforeEach
  void setUp() {
    repository = mock(EventoPendienteRepository.class);
    outboxService = mock(OutboxService.class);
    dispatcher = new OutboxDispatcher(repository, outboxService);
  }

  @Test
  @DisplayName("Despacha todos los pendientes y sigue aunque uno falle")
  void testDespachaTodos() {
    EventoPendiente primero = evento("1");
    EventoPendiente segundo = evento("2");
    when(repository.findByEstadoOrderByCreadoEnAscIdAsc(EstadoEventoPendiente.PENDIENTE))
        .thenReturn(List.of(primero, segundo));
    doThrow(new RuntimeException("fallo de base"))
        .when(outboxService).intentar("1");

    dispatcher.despachar();

    verify(outboxService).intentar("1");
    verify(outboxService).intentar("2");
  }

  @Test
  @DisplayName("Sin pendientes no llama al OutboxService")
  void testSinPendientes() {
    when(repository.findByEstadoOrderByCreadoEnAscIdAsc(EstadoEventoPendiente.PENDIENTE))
        .thenReturn(List.of());

    dispatcher.despachar();

    verifyNoInteractions(outboxService);
  }

  private EventoPendiente evento(String id) {
    return new EventoPendiente(
        id,
        DestinoEvento.DONACIONES,
        TipoEventoOutbox.ESTADO,
        "{}",
        EstadoEventoPendiente.PENDIENTE,
        Instant.parse("2026-11-25T12:00:00Z"),
        null);
  }
}
