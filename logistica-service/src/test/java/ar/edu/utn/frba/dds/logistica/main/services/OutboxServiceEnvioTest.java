package ar.edu.utn.frba.dds.logistica.main.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.dds.logistica.main.dtos.outbox.EstadoDonacionPayload;
import ar.edu.utn.frba.dds.logistica.main.infrastructure.DonacionesClient;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.DestinoEvento;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.EstadoEventoPendiente;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.EventoPendiente;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.TipoEventoOutbox;
import ar.edu.utn.frba.dds.logistica.main.repositories.EventoPendienteRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import dev.morphia.Datastore;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

class OutboxServiceEnvioTest {
  private EventoPendienteRepository repository;
  private DonacionesClient donacionesClient;
  private ObjectMapper objectMapper;
  private OutboxService service;

  @BeforeEach
  void setUp() {
    repository = mock(EventoPendienteRepository.class);
    donacionesClient = mock(DonacionesClient.class);
    objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    service = spy(new OutboxService(
        mock(Datastore.class),
        repository,
        donacionesClient,
        objectMapper,
        Clock.systemUTC()));
  }

  @Test
  @DisplayName("Un envío exitoso marca el evento ENTREGADO")
  void testEntregaExitosa() throws Exception {
    EventoPendiente evento = evento(EstadoEventoPendiente.PENDIENTE);
    when(repository.findById("1")).thenReturn(Optional.of(evento));
    doNothing().when(service).enviar(any());

    service.intentar("1");

    assertEquals(EstadoEventoPendiente.ENTREGADO, evento.getEstado());
    verify(repository).guardar(evento);
  }

  @Test
  @DisplayName("Un evento ESTADO deserializa el payload y llama a donaciones")
  void testEstadoSeEnviaADonaciones() throws Exception {
    EventoPendiente evento = evento(EstadoEventoPendiente.PENDIENTE);
    evento.setPayload(objectMapper.writeValueAsString(new EstadoDonacionPayload(
        10L,
        "ENTREGADA",
        "Entrega exitosa",
        "Sistema Logistica",
        LocalDate.of(2026, 11, 25))));
    when(repository.findById("1")).thenReturn(Optional.of(evento));

    service.intentar("1");

    assertEquals(EstadoEventoPendiente.ENTREGADO, evento.getEstado());
    verify(donacionesClient).actualizarEstado(
        10L,
        "ENTREGADA",
        "Entrega exitosa",
        "Sistema Logistica",
        LocalDate.of(2026, 11, 25));
  }

  @Test
  @DisplayName("Un 4xx marca el evento FALLIDO")
  void testErrorPermanente() throws Exception {
    EventoPendiente evento = evento(EstadoEventoPendiente.PENDIENTE);
    when(repository.findById("1")).thenReturn(Optional.of(evento));
    doThrow(new HttpClientErrorException(HttpStatus.BAD_REQUEST))
        .when(service).enviar(any());

    service.intentar("1");

    assertEquals(EstadoEventoPendiente.FALLIDO, evento.getEstado());
    assertNotNull(evento.getUltimoError());
  }

  @Test
  @DisplayName("Un payload inválido marca el evento FALLIDO")
  void testPayloadInvalido() throws Exception {
    EventoPendiente evento = evento(EstadoEventoPendiente.PENDIENTE);
    when(repository.findById("1")).thenReturn(Optional.of(evento));
    doThrow(new JsonProcessingException("payload inválido") {})
        .when(service).enviar(any());

    service.intentar("1");

    assertEquals(EstadoEventoPendiente.FALLIDO, evento.getEstado());
  }

  @Test
  @DisplayName("Un error transitorio deja el evento PENDIENTE")
  void testErrorTransitorio() throws Exception {
    EventoPendiente evento = evento(EstadoEventoPendiente.PENDIENTE);
    when(repository.findById("1")).thenReturn(Optional.of(evento));
    doThrow(new ResourceAccessException("connection refused"))
        .when(service).enviar(any());

    service.intentar("1");

    assertEquals(EstadoEventoPendiente.PENDIENTE, evento.getEstado());
    assertNotNull(evento.getUltimoError());
  }

  @Test
  @DisplayName("Un evento sin tipo queda FALLIDO")
  void testEventoSinTipo() {
    EventoPendiente evento = evento(EstadoEventoPendiente.PENDIENTE);
    evento.setTipo(null);
    when(repository.findById("1")).thenReturn(Optional.of(evento));

    OutboxService realService = new OutboxService(
        mock(Datastore.class), repository, donacionesClient, objectMapper, Clock.systemUTC());
    realService.intentar("1");

    assertEquals(EstadoEventoPendiente.FALLIDO, evento.getEstado());
  }

  @Test
  @DisplayName("Un evento ya entregado no se vuelve a enviar")
  void testEventoYaEntregado() throws Exception {
    EventoPendiente evento = evento(EstadoEventoPendiente.ENTREGADO);
    when(repository.findById("1")).thenReturn(Optional.of(evento));

    service.intentar("1");

    verify(service, never()).enviar(any());
    verify(repository, never()).guardar(any());
  }

  @Test
  @DisplayName("El último error se recorta a 2000 caracteres")
  void testErrorLargoSeRecorta() throws Exception {
    EventoPendiente evento = evento(EstadoEventoPendiente.PENDIENTE);
    when(repository.findById("1")).thenReturn(Optional.of(evento));
    doThrow(new RuntimeException("x".repeat(2500)))
        .when(service).enviar(any());

    service.intentar("1");

    assertEquals(2000, evento.getUltimoError().length());
  }

  private EventoPendiente evento(EstadoEventoPendiente estado) {
    return new EventoPendiente(
        "1",
        DestinoEvento.DONACIONES,
        TipoEventoOutbox.ESTADO,
        "{}",
        estado,
        Instant.parse("2026-11-25T12:00:00Z"),
        null);
  }
}
