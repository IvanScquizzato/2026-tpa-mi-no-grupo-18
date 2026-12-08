package ar.edu.utn.frba.dds.donaciones.main.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.dds.common.exceptions.BusinessException;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.CambiarEstadoRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.NotificacionClient;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.EstadoDeUnaDonacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.TipoDeEstado;
import ar.edu.utn.frba.dds.donaciones.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.main.repositories.SugerenciaMatchRepository;
import ar.edu.utn.frba.dds.donaciones.main.services.DonanteService;
import ar.edu.utn.frba.dds.donaciones.main.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.dds.donaciones.main.services.OutboxService;
import ar.edu.utn.frba.dds.donaciones.main.services.SubcategoriaService;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DonacionServiceImplActualizarEstadoTest {
  @Mock private DonacionRepository donacionRepository;
  @Mock private DonanteService donanteService;
  @Mock private EntidadBeneficiariaService entidadBeneficiariaService;
  @Mock private SubcategoriaService subcategoriaService;
  @Mock private SugerenciaMatchRepository sugerenciaMatchRepository;
  @Mock private OutboxService outboxService;
  @Mock private NotificacionClient notificacionClient;

  private DonacionServiceImpl service;

  @BeforeEach
  void setUp() {
    service = new DonacionServiceImpl(
        donacionRepository,
        donanteService,
        entidadBeneficiariaService,
        subcategoriaService,
        sugerenciaMatchRepository,
        outboxService,
        notificacionClient,
        Clock.systemUTC());
  }

  @Test
  @DisplayName("El doble PATCH con el mismo estado es un no-op 2xx")
  void testMismoEstadoEsNoOp() {
    Donacion donacion = donacion(TipoDeEstado.EN_TRASLADO);
    when(donacionRepository.findById(1L)).thenReturn(Optional.of(donacion));

    DonacionResponse response = service.actualizarEstado(
        1L, request("EN_TRASLADO"));

    assertEquals(TipoDeEstado.EN_TRASLADO, response.estado());
    assertEquals(1, donacion.getEstadosDeDonaciones().size());
    verify(donacionRepository, never()).save(any());
  }

  @Test
  @DisplayName("Un estado terminal no retrocede y responde 2xx")
  void testEstadoTerminalEsNoOp() {
    Donacion donacion = donacion(TipoDeEstado.ENTREGADA);
    when(donacionRepository.findById(1L)).thenReturn(Optional.of(donacion));

    DonacionResponse response = service.actualizarEstado(
        1L, request("EN_TRASLADO"));

    assertEquals(TipoDeEstado.ENTREGADA, response.estado());
    assertEquals(1, donacion.getEstadosDeDonaciones().size());
    verify(donacionRepository, never()).save(any());
  }

  @Test
  @DisplayName("Un evento viejo después de ENTREGADA no retrocede")
  void testEventoViejoDespuesDeTerminal() {
    Donacion donacion = donacion(TipoDeEstado.ENTREGADA);
    when(donacionRepository.findById(1L)).thenReturn(Optional.of(donacion));

    DonacionResponse response = service.actualizarEstado(
        1L, request("LISTA_PARA_ENTREGAR"));

    assertEquals(TipoDeEstado.ENTREGADA, response.estado());
    assertEquals(1, donacion.getEstadosDeDonaciones().size());
  }

  @Test
  @DisplayName("Una transición inválida real devuelve 4xx")
  void testTransicionInvalida() {
    Donacion donacion = donacion(TipoDeEstado.EN_TRASLADO);
    when(donacionRepository.findById(1L)).thenReturn(Optional.of(donacion));

    assertThrows(
        BusinessException.class,
        () -> service.actualizarEstado(1L, request("LISTA_PARA_ENTREGAR")));
  }

  private Donacion donacion(TipoDeEstado estado) {
    Donacion donacion = new Donacion();
    donacion.setId(1L);
    donacion.setIdDonante(5L);
    donacion.setDescripcionGeneral("Donación de prueba");
    donacion.agregarEstado(new EstadoDeUnaDonacion(
        estado, LocalDate.of(2026, 11, 25), "estado inicial", "test"));
    return donacion;
  }

  private CambiarEstadoRequest request(String nuevoEstado) {
    return new CambiarEstadoRequest(
        "motivo", LocalDate.of(2026, 11, 25), nuevoEstado, "test", null);
  }
}
