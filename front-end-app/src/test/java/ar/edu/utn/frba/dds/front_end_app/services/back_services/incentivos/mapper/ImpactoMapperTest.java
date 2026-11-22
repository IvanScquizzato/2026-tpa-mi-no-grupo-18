package ar.edu.utn.frba.dds.front_end_app.services.back_services.incentivos.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.edu.utn.frba.dds.front_end_app.dto.ImpactoVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.MetricasResponse;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ImpactoMapperTest {

  @Test
  @DisplayName("Mapa vacío: ceros, sin ranking y sin períodos")
  void mapaVacio() {
    ImpactoVistaDto vista = ImpactoMapper.aVista(
        new MetricasResponse(0, 0, Map.of(), Map.of(), 0));

    assertTrue(vista.sinDonaciones());
    assertEquals(0, vista.totalHistoricoDonaciones());
    assertEquals(0, vista.organizacionesAyudadas());
    assertEquals(0, vista.posicionRanking());
    assertEquals("Sin ranking", vista.etiquetaRanking());
    assertTrue(vista.periodos().isEmpty());
    assertFalse(vista.tieneComparacion());
  }

  @Test
  @DisplayName("Un solo mes: se conserva y se resuelve el label de ranking")
  void unMes() {
    ImpactoVistaDto vista = ImpactoMapper.aVista(
        new MetricasResponse(3, 2, Map.of("2026-10", 3), Map.of(), 2));

    assertEquals(1, vista.periodos().size());
    assertEquals("2026-10", vista.periodos().get(0).periodo());
    assertEquals(3, vista.periodos().get(0).cantidad());
    assertEquals("Último ranking", vista.etiquetaRanking());
    assertEquals(2, vista.posicionRanking());
    assertTrue(vista.tieneRanking());
  }

  @Test
  @DisplayName("Más de doce meses: toma los últimos doce")
  void masDeDoceMeses() {
    Map<String, Number> mapa = new LinkedHashMap<>();
    for (int i = 0; i < 13; i++) {
      YearMonth mes = YearMonth.of(2025, 11).plusMonths(i);
      mapa.put(mes.toString(), i);
    }

    ImpactoVistaDto vista = ImpactoMapper.aVista(
        new MetricasResponse(78, 0, mapa, Map.of(), 1));

    assertEquals(12, vista.periodos().size());
    assertEquals("2025-12", vista.periodos().get(0).periodo());
    assertEquals("2026-11", vista.periodos().get(11).periodo());
  }

  @Test
  @DisplayName("Ordena períodos y comparación por clave")
  void ordenaPeriodosYComparacion() {
    Map<String, Number> periodos = new LinkedHashMap<>();
    periodos.put("2026-10", 3);
    periodos.put("2026-08", 1);
    periodos.put("2026-09", 2);

    Map<String, Number> comparacion = new LinkedHashMap<>();
    comparacion.put("2026-10", 3);
    comparacion.put("2026-09", 2);

    ImpactoVistaDto vista = ImpactoMapper.aVista(
        new MetricasResponse(6, 0, periodos, comparacion, 1));

    assertEquals("2026-08", vista.periodos().get(0).periodo());
    assertEquals("2026-09", vista.periodos().get(1).periodo());
    assertEquals("2026-10", vista.periodos().get(2).periodo());
    assertTrue(vista.tieneComparacion());
    assertEquals("2026-09", vista.comparacionAnterior().periodo());
    assertEquals("2026-10", vista.comparacionActual().periodo());
    assertEquals(1, vista.variacionComparacion());
    assertEquals("+1", vista.variacionTexto());
  }

  @Test
  @DisplayName("Valores nulos se tratan como cero, sin inventar datos")
  void valoresNulos() {
    ImpactoVistaDto vista = ImpactoMapper.aVista(
        new MetricasResponse(null, null, null, null, null));

    assertEquals(0, vista.totalHistoricoDonaciones());
    assertEquals(0, vista.organizacionesAyudadas());
    assertEquals(0, vista.posicionRanking());
    assertEquals("Sin ranking", vista.etiquetaRanking());
    assertTrue(vista.periodos().isEmpty());
    assertFalse(vista.tieneComparacion());
  }
}
