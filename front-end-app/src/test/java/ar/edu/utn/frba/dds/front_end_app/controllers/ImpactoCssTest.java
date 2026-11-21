package ar.edu.utn.frba.dds.front_end_app.controllers;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

/** Contrato de la hoja de estilos: responsive y alternativa accesible al gráfico. */
class ImpactoCssTest {

  @Test
  @DisplayName("Tiene breakpoints, tabla accesible y respeta reduced motion")
  void tieneResponsiveYAccesibilidad() throws Exception {
    String css = new ClassPathResource("static/css/personaDonante/impacto.css")
        .getContentAsString(StandardCharsets.UTF_8);

    assertTrue(css.contains("@media (max-width: 1024px)"));
    assertTrue(css.contains("@media (max-width: 820px)"));
    assertTrue(css.contains("@media (max-width: 640px)"));
    assertTrue(css.contains(".tablaImpactoAccesible"));
    assertTrue(css.contains("clip: rect(0, 0, 0, 0)"));
    assertTrue(css.contains("prefers-reduced-motion"));
    assertTrue(css.contains(".graficoImpacto"));
    assertTrue(css.contains(".columnaGraficoImpacto"));
  }
}
