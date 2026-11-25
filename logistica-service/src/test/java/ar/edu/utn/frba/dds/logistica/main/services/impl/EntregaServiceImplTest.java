package ar.edu.utn.frba.dds.logistica.main.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.ActualizarEstadoEntregaRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.outbox.EstadoDonacionPayload;
import ar.edu.utn.frba.dds.logistica.main.events.EntregaEventPublisher;
import ar.edu.utn.frba.dds.logistica.main.infrastructure.IncentivosClient;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.DonacionEnEntrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.TipoDeEstadoDonacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.EstadoEntrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.TipoDeEstadoEntrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.DestinoEvento;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.outbox.TipoEventoOutbox;
import ar.edu.utn.frba.dds.logistica.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.logistica.main.services.CamionService;
import ar.edu.utn.frba.dds.logistica.main.services.OutboxService;
import dev.morphia.transactions.MorphiaSession;
import java.time.LocalDate;
import java.util.Optional;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EntregaServiceImplTest {
  private static final LocalDate FECHA = LocalDate.of(2026, 11, 25);

  @Mock private EntregaRepository repository;
  @Mock private IncentivosClient incentivosClient;
  @Mock private DonacionRepository donacionRepository;
  @Mock private EntidadBeneficiariaRepository entidadRepository;
  @Mock private EntregaEventPublisher entregaEventPublisher;
  @Mock private CamionService camionService;
  @Mock private OutboxService outboxService;
  @Mock private MorphiaSession session;

  private Entrega entrega;
  private Donacion donacion;
  private EntidadBeneficiaria entidad;
  private EntregaServiceImpl service;

  @BeforeEach
  void setUp() {
    service = new EntregaServiceImpl(
        repository,
        incentivosClient,
        donacionRepository,
        entidadRepository,
        entregaEventPublisher,
        camionService,
        outboxService);

    entrega = new Entrega();
    entrega.setId(1L);
    entrega.setRazonSocialEntidadBeneficiaria("Entidad");
    entrega.agregarEstado(new EstadoEntrega("", FECHA, TipoDeEstadoEntrega.PENDIENTE));
    entrega.agregarDonacion(new DonacionEnEntrega(10L, "Lácteos", 2.0, 1.0, 5L));

    donacion = new Donacion();
    donacion.setId(10L);
    donacion.setEntidadId(7L);
    donacion.setEstado(TipoDeEstadoDonacion.ASIGNADA_A_RUTA);

    entidad = new EntidadBeneficiaria();
    entidad.setId(7L);
    entidad.setRazonSocial("Entidad");
    entidad.agregarDonacionAsignada(donacion);

    when(repository.findById(1L)).thenReturn(Optional.of(entrega));
    lenient().when(outboxService.guardarConEvento(
        any(), eq(DestinoEvento.DONACIONES), eq(TipoEventoOutbox.ESTADO),
        any(EstadoDonacionPayload.class)))
        .thenAnswer(invocation -> {
          Consumer<MorphiaSession> trabajo = invocation.getArgument(0);
          trabajo.accept(session);
          EstadoDonacionPayload payload = invocation.getArgument(3);
          return "evento-" + payload.idDonacion();
        });
    doAnswer(invocation -> {
      Consumer<MorphiaSession> trabajo = invocation.getArgument(0);
      trabajo.accept(session);
      return null;
    }).when(outboxService).ejecutarEnTransaccion(any());
  }

  @Test
  @DisplayName("EXITOSA encola ENTREGADA y dispara el intento inmediato")
  void testExitosa() {
    when(donacionRepository.findById(10L)).thenReturn(Optional.of(donacion));
    when(entidadRepository.findById(7L)).thenReturn(Optional.of(entidad));

    service.actualizarEstado(1L, request("EXITOSA"));

    ArgumentCaptor<EstadoDonacionPayload> payload =
        ArgumentCaptor.forClass(EstadoDonacionPayload.class);
    verify(outboxService).guardarConEvento(
        any(), eq(DestinoEvento.DONACIONES), eq(TipoEventoOutbox.ESTADO),
        payload.capture());
    assertEquals("ENTREGADA", payload.getValue().nuevoEstado());
    assertEquals(10L, payload.getValue().idDonacion());
    verify(outboxService).intentar("evento-10");
    verify(entregaEventPublisher).publicarEntregaExitosa(entrega);
    verify(incentivosClient).donacionRecibida(10L, "Entidad");
    verify(repository).guardar(entrega, session);
  }

  @Test
  @DisplayName("NO_RECIBIDA encola ENTREGA_FALLIDA y limpia la donación local en la misma transacción")
  void testNoRecibida() {
    when(donacionRepository.findById(10L)).thenReturn(Optional.of(donacion));
    when(entidadRepository.findById(7L, session)).thenReturn(Optional.of(entidad));

    service.actualizarEstado(1L, request("NO_RECIBIDA"));

    ArgumentCaptor<EstadoDonacionPayload> payload =
        ArgumentCaptor.forClass(EstadoDonacionPayload.class);
    verify(outboxService).guardarConEvento(
        any(), eq(DestinoEvento.DONACIONES), eq(TipoEventoOutbox.ESTADO),
        payload.capture());
    assertEquals("ENTREGA_FALLIDA", payload.getValue().nuevoEstado());
    verify(entidadRepository).guardar(entidad, session);
    verify(donacionRepository).eliminar(10L, session);
    verify(outboxService).intentar("evento-10");
    verify(entregaEventPublisher).publicarEntregaNoSatisfactoria(entrega, "motivo");
  }

  @Test
  @DisplayName("EN_CAMINO encola EN_TRASLADO sin escritura local de donación")
  void testEnCamino() {
    service.actualizarEstado(1L, request("EN_CAMINO"));

    ArgumentCaptor<EstadoDonacionPayload> payload =
        ArgumentCaptor.forClass(EstadoDonacionPayload.class);
    verify(outboxService).guardarConEvento(
        any(), eq(DestinoEvento.DONACIONES), eq(TipoEventoOutbox.ESTADO),
        payload.capture());
    assertEquals("EN_TRASLADO", payload.getValue().nuevoEstado());
    verify(outboxService).intentar("evento-10");
    verify(donacionRepository, never()).guardar(any(), eq(session));
  }

  @Test
  @DisplayName("EN_DEPOSITO elimina la donación local sin encolar evento")
  void testEnDeposito() {
    when(donacionRepository.findById(10L)).thenReturn(Optional.of(donacion));

    service.actualizarEstado(1L, request("EN_DEPOSITO"));

    verify(donacionRepository).eliminar(10L, session);
    verify(outboxService, never()).guardarConEvento(
        any(), any(), any(), any(EstadoDonacionPayload.class));
    verify(outboxService, never()).intentar(any());
  }

  private ActualizarEstadoEntregaRequest request(String estado) {
    return new ActualizarEstadoEntregaRequest(estado, "motivo", FECHA);
  }
}
