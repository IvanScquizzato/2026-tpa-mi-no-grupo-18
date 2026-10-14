package ar.edu.utn.frba.dds.front_end_app.services.back_services.incentivos.mapper;

import ar.edu.utn.frba.dds.front_end_app.dto.IncentivosVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.InsigniaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.InsigniaVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.MisionResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.MisionVistaDto;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IncentivosMapperTest {

  @Test
  void combinarSinDatosDelBackendDejaSoloElFallbackIlustrativo() {
    IncentivosVistaDto vista = IncentivosMapper.combinar(List.of(), List.of());

    assertEquals(0, vista.insigniasObtenidas());
    assertEquals(4, vista.insigniasTotales());
    assertEquals(4, vista.misiones().size());
    assertTrue(vista.misiones().stream().allMatch(m -> !"COMPLETADA".equals(m.estado())));
    assertEquals(4, vista.insignias().size());
    assertTrue(vista.insignias().stream().noneMatch(InsigniaVistaDto::obtenida));
  }

  @Test
  void combinarConMisionCompletadaRealLaAgregaAlPrincipioConEstadoCompletada() {
    MisionResponse mision = new MisionResponse(new InsigniaResponse("Donaste mucha ropa"), LocalDate.of(2026, 3, 1));

    IncentivosVistaDto vista = IncentivosMapper.combinar(List.of(mision), List.of());

    assertEquals(5, vista.misiones().size());
    MisionVistaDto real = vista.misiones().get(0);
    assertEquals("COMPLETADA", real.estado());
    assertEquals(100, real.porcentaje());
    assertEquals("Donaste mucha ropa", real.insigniaOtorgada());
    assertTrue(real.descripcion().contains("2026-03-01"));
  }

  @Test
  void combinarConInsigniaRealCuentaComoObtenidaYSumaAlTotal() {
    InsigniaResponse insignia = new InsigniaResponse("Donaste mucha ropa");

    IncentivosVistaDto vista = IncentivosMapper.combinar(List.of(), List.of(insignia));

    assertEquals(1, vista.insigniasObtenidas());
    assertEquals(5, vista.insigniasTotales());
    InsigniaVistaDto real = vista.insignias().get(0);
    assertTrue(real.obtenida());
    assertEquals("Donaste mucha ropa", real.nombre());
  }

  @Test
  void misionSinInsigniaAsociadaNoRompeElMapeo() {
    MisionResponse mision = new MisionResponse(null, null);

    IncentivosVistaDto vista = IncentivosMapper.combinar(List.of(mision), List.of());

    MisionVistaDto real = vista.misiones().get(0);
    assertEquals("COMPLETADA", real.estado());
    assertEquals(null, real.insigniaOtorgada());
  }

  @Test
  void soloFallbackReproduceElContenidoIlustrativoOriginal() {
    IncentivosVistaDto vista = IncentivosMapper.soloFallback();

    assertEquals(5, vista.misiones().size());
    assertEquals(5, vista.insignias().size());
    assertEquals(1, vista.insigniasObtenidas());
    assertEquals(5, vista.insigniasTotales());
    assertEquals("Colaborador", vista.categoriaActual());
  }
}
