package ar.edu.utn.frba.dds.front_end_app.controllers;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

/** Contrato del JS de Incentivos: refresco por evento, sin polling. */
class IncentivosJsTest {

  @Test
  @DisplayName("Se suscribe al destino del usuario y refresca el fragmento sin recargar")
  void refrescaElFragmentoSinRecargar() throws Exception {
    String js = leer("static/js/personaDonante/incentivos.js");

    assertTrue(js.contains("/ws-incentivos"));
    assertTrue(js.contains("SockJS"));
    assertTrue(js.contains("Stomp.over"));
    assertTrue(js.contains("/user/queue/incentivos"));
    assertTrue(js.contains("contenidoIncentivos"));
    assertTrue(js.contains("ESPERA_AGRUPACION_MS"));
    assertTrue(js.contains("300"));
    assertTrue(js.contains("botonActualizarIncentivos"));
    assertTrue(js.contains("inicializarFiltrosMisiones()"));

    assertFalse(js.contains("setInterval"));
    assertFalse(js.contains("location.reload"));
    assertFalse(js.contains("EventSource"));
  }

  @Test
  @DisplayName("Reintenta con backoff creciente y avisa cuando está desconectado")
  void reconectaConBackoffYAvisa() throws Exception {
    String js = leer("static/js/personaDonante/incentivos.js");

    assertTrue(js.contains("ESPERA_RECONEXION_INICIAL_MS"));
    assertTrue(js.contains("ESPERA_RECONEXION_MAXIMA_MS"));
    assertTrue(js.contains("Math.min(esperaReconexion * 2"));
    assertTrue(js.contains("avisoActualizacionIncentivos"));
  }

  private static String leer(String classpath) throws Exception {
    return new ClassPathResource(classpath).getContentAsString(StandardCharsets.UTF_8);
  }
}
