package ar.edu.utn.frba.dds.logistica.main.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.DestinoEvento;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.EstadoEventoPendiente;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.EventoPendiente;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.TipoEventoOutbox;
import ar.edu.utn.frba.dds.logistica.main.infrastructure.DonacionesClient;
import ar.edu.utn.frba.dds.logistica.main.repositories.EventoPendienteRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.morphia.Datastore;
import dev.morphia.transactions.MorphiaSession;
import dev.morphia.transactions.MorphiaTransaction;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;

class OutboxServiceTest {
  private Datastore datastore;
  private EventoPendienteRepository repository;
  private MorphiaSession session;
  private OutboxService service;

  @BeforeEach
  void setUp() {
    datastore = mock(Datastore.class);
    repository = mock(EventoPendienteRepository.class);
    session = mock(MorphiaSession.class);
    Clock clock = Clock.fixed(
        Instant.parse("2026-11-25T12:00:00Z"), ZoneOffset.UTC);
    service = new OutboxService(
        datastore,
        repository,
        mock(DonacionesClient.class),
        new ObjectMapper(),
        clock);
    when(datastore.withTransaction(
        ArgumentMatchers.<MorphiaTransaction<Object>>any()))
        .thenAnswer(invocation -> {
          MorphiaTransaction<Object> transaction = invocation.getArgument(0);
          return transaction.execute(session);
        });
  }

  @Test
  @DisplayName("El evento se guarda en la transacción y no dispara el envío")
  @SuppressWarnings("unchecked")
  void testGuardarConEvento() {
    Consumer<MorphiaSession> trabajo = mock(Consumer.class);

    String eventoId = service.guardarConEvento(
        trabajo,
        DestinoEvento.DONACIONES,
        TipoEventoOutbox.ESTADO,
        "{}");

    assertNotNull(eventoId);
    verify(trabajo).accept(session);
    ArgumentCaptor<EventoPendiente> captor =
        ArgumentCaptor.forClass(EventoPendiente.class);
    verify(repository).guardar(captor.capture(), eq(session));
    EventoPendiente evento = captor.getValue();
    assertEquals(eventoId, evento.getId());
    assertEquals(EstadoEventoPendiente.PENDIENTE, evento.getEstado());
    assertEquals(Instant.parse("2026-11-25T12:00:00Z"), evento.getCreadoEn());
  }

  @Test
  @DisplayName("Si la transacción falla no se guarda ni se dispara el envío")
  @SuppressWarnings("unchecked")
  void testFalloDeTransaccionNoDispara() {
    doThrow(new RuntimeException("rollback"))
        .when(datastore)
        .withTransaction(ArgumentMatchers.<MorphiaTransaction<Object>>any());

    assertThrows(RuntimeException.class, () -> service.guardarConEvento(
        mock(Consumer.class),
        DestinoEvento.DONACIONES,
        TipoEventoOutbox.ESTADO,
        "{}"));

    verifyNoInteractions(repository);
  }
}
