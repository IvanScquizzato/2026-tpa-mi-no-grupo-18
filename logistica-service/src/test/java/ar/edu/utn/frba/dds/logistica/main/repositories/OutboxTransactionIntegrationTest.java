package ar.edu.utn.frba.dds.logistica.main.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.DestinoEvento;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.EstadoEventoPendiente;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.EventoPendiente;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.TipoEventoOutbox;
import ar.edu.utn.frba.dds.logistica.main.infrastructure.DonacionesClient;
import ar.edu.utn.frba.dds.logistica.main.repositories.impl.DonacionRepositoryImpl;
import ar.edu.utn.frba.dds.logistica.main.repositories.impl.EventoPendienteRepositoryImpl;
import ar.edu.utn.frba.dds.logistica.main.services.OutboxService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import dev.morphia.Datastore;
import dev.morphia.Morphia;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.bson.Document;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.MongoDBContainer;

class OutboxTransactionIntegrationTest {
  private static final MongoDBContainer MONGO = new MongoDBContainer("mongo:7.0");

  private static MongoClient client;
  private static Datastore datastore;
  private static EventoPendienteRepository eventoRepository;
  private static DonacionRepository donacionRepository;
  private static OutboxService outboxService;

  @BeforeAll
  static void setUp() {
    MONGO.start();
    client = MongoClients.create(MONGO.getReplicaSetUrl("logistica-test"));
    datastore = Morphia.createDatastore(client, "logistica-test");
    datastore.getMapper().map(Donacion.class, EventoPendiente.class);
    datastore.ensureIndexes();

    eventoRepository = new EventoPendienteRepositoryImpl(datastore);
    donacionRepository = new DonacionRepositoryImpl(datastore);
    outboxService = new OutboxService(
        datastore,
        eventoRepository,
        mock(DonacionesClient.class),
        new ObjectMapper(),
        Clock.systemUTC());
  }

  @AfterAll
  static void tearDown() {
    if (client != null) {
      client.close();
    }
    MONGO.stop();
  }

  @BeforeEach
  void limpiar() {
    eventoRepository.deleteAll();
    donacionRepository.deleteAll();
    assertEquals(0, eventoRepository.findAll().size(), "eventos residuales");
    assertEquals(0, donacionRepository.findAll().size(), "donaciones residuales");
  }

  @Test
  @DisplayName("El replica set de un nodo está activo")
  void testReplicaSetActivo() {
    Document status = client.getDatabase("admin")
        .runCommand(new Document("replSetGetStatus", 1));

    assertEquals(1.0, status.getDouble("ok"));
  }

  @Test
  @DisplayName("El negocio y el evento commitean juntos")
  void testCommitPersisteNegocioYEvento() {
    Donacion donacion = donacion(1L);

    String eventoId = outboxService.guardarConEvento(
        session -> donacionRepository.guardar(donacion, session),
        DestinoEvento.DONACIONES,
        TipoEventoOutbox.ESTADO,
        "{}");

    assertTrue(donacionRepository.findById(1L).isPresent());
    EventoPendiente evento = eventoRepository.findById(eventoId).orElseThrow();
    assertEquals(EstadoEventoPendiente.PENDIENTE, evento.getEstado());
    assertEquals(DestinoEvento.DONACIONES, evento.getDestino());
    assertEquals(TipoEventoOutbox.ESTADO, evento.getTipo());
  }

  @Test
  @DisplayName("El rollback no deja ni negocio ni evento")
  void testRollbackNoDejaNinguno() {
    Donacion donacion = donacion(2L);

    assertThrows(IllegalStateException.class, () -> outboxService.guardarConEvento(
        session -> {
          donacionRepository.guardar(donacion, session);
          throw new IllegalStateException("fallo de negocio");
        },
        DestinoEvento.DONACIONES,
        TipoEventoOutbox.ESTADO,
        "{}"));

    assertTrue(donacionRepository.findById(2L).isEmpty());
    assertTrue(eventoRepository.findAll().isEmpty());
  }

  @Test
  @DisplayName("Los pendientes se ordenan por creadoEn e id")
  void testPendientesOrdenados() {
    EventoPendiente segundo = evento("2", "2026-11-25T13:00:00Z");
    EventoPendiente primero = evento("1", "2026-11-25T12:00:00Z");
    eventoRepository.guardar(segundo);
    eventoRepository.guardar(primero);

    List<EventoPendiente> pendientes = eventoRepository
        .findByEstadoOrderByCreadoEnAscIdAsc(EstadoEventoPendiente.PENDIENTE);

    assertEquals(
        List.of("1", "2"),
        pendientes.stream().map(EventoPendiente::getId).toList());
  }

  private Donacion donacion(Long id) {
    Donacion donacion = new Donacion();
    donacion.setId(id);
    return donacion;
  }

  private EventoPendiente evento(String id, String creadoEn) {
    return new EventoPendiente(
        id,
        DestinoEvento.DONACIONES,
        TipoEventoOutbox.ESTADO,
        "{}",
        EstadoEventoPendiente.PENDIENTE,
        Instant.parse(creadoEn),
        null);
  }
}
