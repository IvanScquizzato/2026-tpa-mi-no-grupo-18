package ar.edu.utn.frba.dds.donaciones.main.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.dds.common.exceptions.BusinessException;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.DonacionFiltro;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.EstadoDeUnaDonacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.TipoDeEstado;
import ar.edu.utn.frba.dds.donaciones.main.repositories.DonacionRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.jpa.domain.Specification;

class DonacionFiltradasServiceTest {

  private DonacionRepository donacionRepository;
  private DonacionServiceImpl donacionService;

  @BeforeEach
  void setUp() {
    donacionRepository = Mockito.mock(DonacionRepository.class);
    donacionService = new DonacionServiceImpl(donacionRepository, null, null, null, null, null,
        null, null, Clock.system(ZoneId.of("America/Argentina/Buenos_Aires")));
  }

  @Test
  @DisplayName("Consulta con la Specification y mapea cada donacion a su DTO")
  void filtraYMapea() {
    Donacion donacion = new Donacion();
    donacion.setId(9L);
    donacion.setDescripcionGeneral("Arroz");
    donacion.agregarEstado(
        new EstadoDeUnaDonacion(TipoDeEstado.ENTREGADA, LocalDate.of(2026, 3, 10), null, null));
    when(donacionRepository.findAll(any(Specification.class))).thenReturn(List.of(donacion));

    List<DonacionResponse> respuesta = donacionService.obtenerDonacionesFiltradas(
        new DonacionFiltro(1L, TipoDeEstado.ENTREGADA, List.of(2L), null, null,
            "2026-01-01", "2026-12-31"));

    assertEquals(1, respuesta.size());
    assertEquals(9L, respuesta.get(0).id());
    assertEquals(TipoDeEstado.ENTREGADA, respuesta.get(0).estado());
    verify(donacionRepository).findAll(any(Specification.class));
  }

  @Test
  @DisplayName("Un filtro nulo equivale a sin filtros")
  void filtroNuloNoRestringe() {
    when(donacionRepository.findAll(any(Specification.class))).thenReturn(List.of());

    assertEquals(0, donacionService.obtenerDonacionesFiltradas(null).size());
    verify(donacionRepository).findAll(any(Specification.class));
  }

  @Test
  @DisplayName("Fecha con formato invalido responde BusinessException sin consultar")
  void fechaInvalida() {
    DonacionFiltro filtro = new DonacionFiltro(null, null, null, null, null, "10/03/2026", null);

    assertThrows(BusinessException.class, () -> donacionService.obtenerDonacionesFiltradas(filtro));
    verify(donacionRepository, never()).findAll(any(Specification.class));
  }
}
