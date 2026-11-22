package ar.edu.utn.frba.dds.front_end_app.controllers;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

/** Contrato del JS de Mi impacto: dibuja el gráfico y no abre canales en vivo. */
class ImpactoJsTest {

  @Test
  @DisplayName("Dibuja el gráfico, maneja Actualizar y no usa polling/WebSocket/SSE")
  void dibujaGraficoYNoUsaTiempoReal() throws Exception {
    String js = new ClassPathResource("static/js/personaDonante/impacto.js")
        .getContentAsString(StandardCharsets.UTF_8);

    assertTrue(js.contains("graficoImpacto"));
    assertTrue(js.contains("barraGraficoImpacto"));
    assertTrue(js.contains("botonActualizarImpacto"));
    assertTrue(js.contains("window.location.reload"));
    assertFalse(js.contains("setInterval"));
    assertFalse(js.contains("setTimeout"));
    assertFalse(js.contains("WebSocket"));
    assertFalse(js.contains("EventSource"));
  }
}
