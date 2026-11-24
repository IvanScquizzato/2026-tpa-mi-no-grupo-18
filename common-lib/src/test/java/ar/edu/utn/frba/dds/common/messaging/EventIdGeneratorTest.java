package ar.edu.utn.frba.dds.common.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EventIdGeneratorTest {

  @Test
  @DisplayName("El mismo hecho de negocio produce el mismo eventId")
  void mismoHechoMismoEventId() {
    UUID primero = EventIdGenerator.generar(
        "donaciones-service", EventsTypeEnum.ASIGNACION_DONANTE, 7L, "donacion-42|comedor");
    UUID segundo = EventIdGenerator.generar(
        "donaciones-service", EventsTypeEnum.ASIGNACION_DONANTE, 7L, "donacion-42|comedor");

    assertEquals(primero, segundo);
  }

  @Test
  @DisplayName("Hechos distintos producen eventId distintos")
  void hechosDistintosEventIdDistintos() {
    UUID asignacion = EventIdGenerator.generar(
        "donaciones-service", EventsTypeEnum.ASIGNACION_DONANTE, 7L, "donacion-42");
    UUID entrega = EventIdGenerator.generar(
        "donaciones-service", EventsTypeEnum.ENTREGA_EXITO, 7L, "donacion-42");
    UUID otroDestinatario = EventIdGenerator.generar(
        "donaciones-service", EventsTypeEnum.ASIGNACION_DONANTE, 8L, "donacion-42");

    assertNotEquals(asignacion, entrega);
    assertNotEquals(asignacion, otroDestinatario);
  }

  @Test
  @DisplayName("La referencia se normaliza y admite null")
  void normalizaReferencia() {
    UUID conMayusculas = EventIdGenerator.generar(
        "donaciones-service", EventsTypeEnum.GENERAL, 1L, "  Comedor Los Bajitos ");
    UUID conMinusculas = EventIdGenerator.generar(
        "donaciones-service", EventsTypeEnum.GENERAL, 1L, "comedor los bajitos");

    assertEquals(conMayusculas, conMinusculas);
    assertNotNull(EventIdGenerator.generar(null, null, null, null));
  }

  @Test
  @DisplayName("El período mensual separa ocurrencias legítimas de inactividad")
  void periodoMensualFormaParteDeLaClave() {
    UUID evento = EventIdGenerator.generarConPeriodoMensual(
        "donaciones-service", EventsTypeEnum.INACTIVIDAD, 3L, "sin-donaciones");

    assertNotNull(evento);
    assertEquals(evento, EventIdGenerator.generarConPeriodoMensual(
        "donaciones-service", EventsTypeEnum.INACTIVIDAD, 3L, "sin-donaciones"));
  }
}
