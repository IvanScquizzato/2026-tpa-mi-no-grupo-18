package ar.edu.utn.frba.dds.donaciones.schedulers;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.DestinoEvento;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.EstadoEventoPendiente;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.EventoPendiente;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.TipoEventoOutbox;
import ar.edu.utn.frba.dds.donaciones.main.repositories.EventoPendienteRepository;
import ar.edu.utn.frba.dds.donaciones.main.services.OutboxService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class OutboxDispatcherTest {

  private EventoPendienteRepository repository;
  private OutboxService outboxService;
  private OutboxDispatcher dispatcher;

  @BeforeEach
  void setUp() {
    repository = Mockito.mock(EventoPendienteRepository.class);
    outboxService = Mockito.mock(OutboxService.class);
    dispatcher = new OutboxDispatcher(repository, outboxService);
  }

  @Test
  @DisplayName("Despacha todos los pendientes y sigue aunque uno falle")
  void testDespachaTodos() {
    EventoPendiente primero = evento(1L);
    EventoPendiente segundo = evento(2L);
    when(repository.findByEstadoOrderByCreadoEnAscIdAsc(EstadoEventoPendiente.PENDIENTE))
        .thenReturn(List.of(primero, segundo));
    doThrow(new RuntimeException("fallo de base"))
        .when(outboxService).intentar(1L);

    dispatcher.despachar();

    verify(outboxService).intentar(1L);
    verify(outboxService).intentar(2L);
  }

  @Test
  @DisplayName("Sin pendientes no llama al outbox service")
  void testSinPendientes() {
    when(repository.findByEstadoOrderByCreadoEnAscIdAsc(EstadoEventoPendiente.PENDIENTE))
        .thenReturn(List.of());

    dispatcher.despachar();

    verifyNoInteractions(outboxService);
  }

  private EventoPendiente evento(Long id) {
    return new EventoPendiente(
        id,
        DestinoEvento.INCENTIVOS,
        TipoEventoOutbox.DONACION_ACTUALIZADA,
        "{}",
        EstadoEventoPendiente.PENDIENTE,
        LocalDateTime.now(),
        null);
  }
}
