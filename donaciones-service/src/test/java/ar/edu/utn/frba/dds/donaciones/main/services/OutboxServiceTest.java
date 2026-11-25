package ar.edu.utn.frba.dds.donaciones.main.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import ar.edu.utn.frba.dds.donaciones.main.dtos.outbox.AsignacionPayload;
import ar.edu.utn.frba.dds.donaciones.main.dtos.outbox.DonacionActualizadaPayload;
import ar.edu.utn.frba.dds.donaciones.main.dtos.outbox.DonacionCreadaPayload;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.IncentivosClient;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.LogisticaClient;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.DestinoEvento;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.EstadoEventoPendiente;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.EventoPendiente;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.outbox.TipoEventoOutbox;
import ar.edu.utn.frba.dds.donaciones.main.repositories.EventoPendienteRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mockito.Mockito;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactory;
import org.springframework.http.HttpStatus;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.SharedEntityManagerCreator;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class OutboxServiceTest {

  private EntityManagerFactory emf;
  private EventoPendienteRepository repository;
  private TransactionTemplate transactionTemplate;
  private IncentivosClient incentivosClient;
  private LogisticaClient logisticaClient;
  private ObjectMapper objectMapper;
  private OutboxService outboxService;

  @BeforeAll
  void bootstrap() {
    Configuration cfg = new Configuration();
    cfg.addAnnotatedClass(EventoPendiente.class);
    cfg.setProperty(AvailableSettings.JAKARTA_JDBC_DRIVER, "org.h2.Driver");
    cfg.setProperty(AvailableSettings.JAKARTA_JDBC_URL,
        "jdbc:h2:mem:outboxService;DB_CLOSE_DELAY=-1;MODE=MySQL");
    cfg.setProperty(AvailableSettings.JAKARTA_JDBC_USER, "sa");
    cfg.setProperty(AvailableSettings.JAKARTA_JDBC_PASSWORD, "");
    cfg.setProperty(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, "create-drop");
    SessionFactory sf = cfg.buildSessionFactory();
    emf = sf;

    EntityManager sharedEm = SharedEntityManagerCreator.createSharedEntityManager(emf);
    repository = new JpaRepositoryFactory(sharedEm).getRepository(EventoPendienteRepository.class);
    JpaTransactionManager transactionManager = new JpaTransactionManager(emf);
    transactionTemplate = new TransactionTemplate(transactionManager);

    objectMapper = JsonMapper.builder().findAndAddModules().build();
    incentivosClient = Mockito.mock(IncentivosClient.class);
    logisticaClient = Mockito.mock(LogisticaClient.class);
    Clock clock = Clock.fixed(
        Instant.parse("2026-10-15T12:00:00Z"),
        ZoneId.of("America/Argentina/Buenos_Aires"));
    outboxService = new OutboxService(
        repository, objectMapper, incentivosClient, logisticaClient,
        transactionManager, clock);
  }

  @BeforeEach
  void limpiar() {
    transactionTemplate.execute(status -> {
      repository.deleteAll();
      return null;
    });
    Mockito.reset(incentivosClient);
    Mockito.reset(logisticaClient);
  }

  @AfterAll
  void shutdown() {
    if (emf != null && emf.isOpen()) {
      emf.close();
    }
  }

  @Test
  @DisplayName("El commit persiste el evento y dispara el intento inmediato")
  void testCommitPersisteYDispara() {
    Long eventoId = transactionTemplate.execute(status ->
        outboxService.encolarDonacionActualizada(10L, "Comedor"));

    assertNotNull(eventoId);
    EventoPendiente evento = transactionTemplate.execute(status ->
        repository.findById(eventoId).orElseThrow());
    assertEquals(EstadoEventoPendiente.ENTREGADO, evento.getEstado());
    verify(incentivosClient).actualizarDonacion(10L, "Comedor");
  }

  @Test
  @DisplayName("El rollback no persiste el evento ni dispara el intento")
  void testRollbackNoPersisteNiDispara() {
    transactionTemplate.execute(status -> {
      outboxService.encolarDonacionActualizada(10L, "Comedor");
      status.setRollbackOnly();
      return null;
    });

    Long cantidad = transactionTemplate.execute(status -> repository.count());
    assertEquals(0L, cantidad);
    verifyNoInteractions(incentivosClient);
  }

  @Test
  @DisplayName("El commit de una asignación la persiste y dispara el intento inmediato a logística")
  void testCommitAsignacionPersisteYDispara() {
    Long eventoId = transactionTemplate.execute(status ->
        outboxService.encolarAsignacion(asignacionPayload()));

    assertNotNull(eventoId);
    EventoPendiente evento = buscar(eventoId);
    assertEquals(DestinoEvento.LOGISTICA, evento.getDestino());
    assertEquals(TipoEventoOutbox.ASIGNACION, evento.getTipo());
    assertEquals(EstadoEventoPendiente.ENTREGADO, evento.getEstado());
    verify(logisticaClient).donacionAsignada(
        10L, 5L, "Lácteos", 2.0, LocalDate.of(2026, 10, 15),
        "Comedor", 7L, 9L, "Calle 1", -34.6, -58.3);
  }

  @Test
  @DisplayName("El rollback de una asignación no persiste el evento ni llama a logística")
  void testRollbackAsignacionNoPersisteNiDispara() {
    transactionTemplate.execute(status -> {
      outboxService.encolarAsignacion(asignacionPayload());
      status.setRollbackOnly();
      return null;
    });

    Long cantidad = transactionTemplate.execute(status -> repository.count());
    assertEquals(0L, cantidad);
    verifyNoInteractions(logisticaClient);
  }

  @Test
  @DisplayName("ASIGNACION exitosa deserializa el payload y llama a logística")
  void testEntregaAsignacion() {
    Long eventoId = guardarEvento(
        DestinoEvento.LOGISTICA,
        TipoEventoOutbox.ASIGNACION,
        objectMapper.writeValueAsString(asignacionPayload()));

    outboxService.intentar(eventoId);

    assertEquals(EstadoEventoPendiente.ENTREGADO, buscar(eventoId).getEstado());
    verify(logisticaClient).donacionAsignada(
        10L, 5L, "Lácteos", 2.0, LocalDate.of(2026, 10, 15),
        "Comedor", 7L, 9L, "Calle 1", -34.6, -58.3);
  }

  @Test
  @DisplayName("Un fallo transitorio de logística deja el evento PENDIENTE sin propagar")
  void testAsignacionErrorTransitorioNoRompe() {
    Long eventoId = guardarEvento(
        DestinoEvento.LOGISTICA,
        TipoEventoOutbox.ASIGNACION,
        objectMapper.writeValueAsString(asignacionPayload()));
    doThrow(new ResourceAccessException("Connection refused"))
        .when(logisticaClient).donacionAsignada(
            anyLong(), anyLong(), anyString(), anyDouble(), any(), anyString(),
            anyLong(), anyLong(), anyString(), anyDouble(), anyDouble());

    outboxService.intentar(eventoId);

    EventoPendiente evento = buscar(eventoId);
    assertEquals(EstadoEventoPendiente.PENDIENTE, evento.getEstado());
    assertNotNull(evento.getUltimoError());
  }

  @Test
  @DisplayName("DONACION_ACTUALIZADA exitosa marca ENTREGADO")
  void testEntregaActualizada() {
    Long eventoId = guardarEvento(
        TipoEventoOutbox.DONACION_ACTUALIZADA,
        objectMapper.writeValueAsString(new DonacionActualizadaPayload(10L, "Comedor")));

    outboxService.intentar(eventoId);

    EventoPendiente evento = buscar(eventoId);
    assertEquals(EstadoEventoPendiente.ENTREGADO, evento.getEstado());
    verify(incentivosClient).actualizarDonacion(10L, "Comedor");
  }

  @Test
  @DisplayName("DONACION_CREADA exitosa deserializa el payload y llama al cliente")
  void testEntregaCreada() {
    Long eventoId = guardarEvento(
        TipoEventoOutbox.DONACION_CREADA,
        objectMapper.writeValueAsString(new DonacionCreadaPayload(
            10L, 5L, 2.0, "Lácteos", "Alimentos", LocalDate.of(2026, 10, 15), null)));

    outboxService.intentar(eventoId);

    assertEquals(EstadoEventoPendiente.ENTREGADO, buscar(eventoId).getEstado());
    verify(incentivosClient).agregarDonacion(
        10L, 5L, 2.0, "Lácteos", "Alimentos", LocalDate.of(2026, 10, 15), null);
  }

  @Test
  @DisplayName("Un 4xx marca FALLIDO")
  void testErrorPermanente() {
    Long eventoId = guardarEvento(
        TipoEventoOutbox.DONACION_ACTUALIZADA,
        objectMapper.writeValueAsString(new DonacionActualizadaPayload(10L, "Comedor")));
    doThrow(new HttpClientErrorException(HttpStatus.BAD_REQUEST))
        .when(incentivosClient).actualizarDonacion(anyLong(), anyString());

    outboxService.intentar(eventoId);

    EventoPendiente evento = buscar(eventoId);
    assertEquals(EstadoEventoPendiente.FALLIDO, evento.getEstado());
    assertNotNull(evento.getUltimoError());
  }

  @Test
  @DisplayName("Un 5xx deja PENDIENTE con el último error")
  void testErrorTransitorio() {
    Long eventoId = guardarEvento(
        TipoEventoOutbox.DONACION_ACTUALIZADA,
        objectMapper.writeValueAsString(new DonacionActualizadaPayload(10L, "Comedor")));
    doThrow(new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR))
        .when(incentivosClient).actualizarDonacion(anyLong(), anyString());

    outboxService.intentar(eventoId);

    EventoPendiente evento = buscar(eventoId);
    assertEquals(EstadoEventoPendiente.PENDIENTE, evento.getEstado());
    assertNotNull(evento.getUltimoError());
  }

  @Test
  @DisplayName("Un payload inválido marca FALLIDO")
  void testPayloadInvalido() {
    Long eventoId = guardarEvento(TipoEventoOutbox.DONACION_CREADA, "{no-es-json");

    outboxService.intentar(eventoId);

    assertEquals(EstadoEventoPendiente.FALLIDO, buscar(eventoId).getEstado());
  }

  @Test
  @DisplayName("El último error se recorta a 2000 caracteres")
  void testErrorLargoSeRecorta() {
    Long eventoId = guardarEvento(
        TipoEventoOutbox.DONACION_ACTUALIZADA,
        objectMapper.writeValueAsString(new DonacionActualizadaPayload(10L, "Comedor")));
    doThrow(new RuntimeException("x".repeat(2500)))
        .when(incentivosClient).actualizarDonacion(anyLong(), anyString());

    outboxService.intentar(eventoId);

    assertEquals(2000, buscar(eventoId).getUltimoError().length());
  }

  @Test
  @DisplayName("Un evento ya entregado no se vuelve a enviar")
  void testEventoYaEntregado() {
    Long eventoId = guardarEvento(
        TipoEventoOutbox.DONACION_ACTUALIZADA,
        objectMapper.writeValueAsString(new DonacionActualizadaPayload(10L, "Comedor")));
    outboxService.intentar(eventoId);
    Mockito.reset(incentivosClient);

    outboxService.intentar(eventoId);

    verifyNoInteractions(incentivosClient);
  }

  private Long guardarEvento(TipoEventoOutbox tipo, String payload) {
    return guardarEvento(DestinoEvento.INCENTIVOS, tipo, payload);
  }

  private Long guardarEvento(
      DestinoEvento destino,
      TipoEventoOutbox tipo,
      String payload) {
    EventoPendiente evento = new EventoPendiente(
        null,
        destino,
        tipo,
        payload,
        EstadoEventoPendiente.PENDIENTE,
        LocalDateTime.now(),
        null);
    return transactionTemplate.execute(status -> repository.save(evento).getId());
  }

  private AsignacionPayload asignacionPayload() {
    return new AsignacionPayload(
        10L,
        5L,
        "Lácteos",
        2.0,
        LocalDate.of(2026, 10, 15),
        "Comedor",
        7L,
        9L,
        "Calle 1",
        -34.6,
        -58.3);
  }

  private EventoPendiente buscar(Long eventoId) {
    return transactionTemplate.execute(status ->
        repository.findById(eventoId).orElseThrow());
  }
}
