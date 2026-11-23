package ar.edu.utn.frba.dds.front_end_app.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MetricasResponseTest {

  private final ObjectMapper objectMapper = new ObjectMapper();

  @Test
  @DisplayName("Deserializa donacionesPorPeriodo y comparacionDeMeses")
  void deserializaPeriodosYComparacion() throws Exception {
    String json = """
        {
          "totalHistoricoDonaciones": 7,
          "posicionRanking": 3,
          "donacionesPorPeriodo": {"2026-08": 2, "2026-09": 5},
          "comparacionDeMeses": {"2026-09": 5, "2026-10": 1},
          "organizacionesQueAyudo": 4
        }
        """;

    MetricasResponse response = objectMapper.readValue(json, MetricasResponse.class);

    assertEquals(7, response.totalHistoricoDonaciones().intValue());
    assertEquals(3, response.posicionRanking().intValue());
    assertEquals(2, response.donacionesPorPeriodo().get("2026-08").intValue());
    assertEquals(5, response.donacionesPorPeriodo().get("2026-09").intValue());
    assertEquals(5, response.comparacionDeMeses().get("2026-09").intValue());
    assertEquals(1, response.comparacionDeMeses().get("2026-10").intValue());
    assertEquals(4, response.organizacionesQueAyudo().intValue());
  }

  @Test
  @DisplayName("Ignora campos desconocidos que agregue el backend")
  void ignoraCamposDesconocidos() throws Exception {
    MetricasResponse response = objectMapper.readValue(
        "{\"totalHistoricoDonaciones\":1,\"campoNuevo\":true}",
        MetricasResponse.class);

    assertEquals(1, response.totalHistoricoDonaciones().intValue());
    assertNull(response.posicionRanking());
  }
}
