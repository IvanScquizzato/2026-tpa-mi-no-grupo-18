package ar.edu.utn.frba.dds.common.messaging;

import ar.edu.utn.frba.dds.common.config.AppClock;
import java.nio.charset.StandardCharsets;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Genera identificadores determinísticos de evento a partir del hecho de negocio.
 *
 * <p>Un mismo hecho (misma donación, mismo destinatario y mismo tipo) produce siempre
 * el mismo UUID. Eso permite que el consumidor deduplique tanto un redelivery del broker
 * como una republicación del productor.</p>
 */
public final class EventIdGenerator {

  private static final DateTimeFormatter PERIODO_MENSUAL = DateTimeFormatter.ofPattern("yyyy-MM");

  private EventIdGenerator() {
  }

  public static UUID generar(String origen, EventsTypeEnum tipo, Long idDestinatario,
                             String referencia) {
    String base = String.join("|",
        normalizar(origen),
        tipo != null ? tipo.name() : "SIN_TIPO",
        idDestinatario != null ? idDestinatario.toString() : "SIN_DESTINATARIO",
        normalizar(referencia));
    return UUID.nameUUIDFromBytes(base.getBytes(StandardCharsets.UTF_8));
  }

  /**
   * Para eventos que se repiten legítimamente en el tiempo (por ejemplo, inactividad
   * mensual): el período forma parte de la clave para no colapsar dos ocurrencias válidas.
   */
  public static UUID generarConPeriodoMensual(String origen, EventsTypeEnum tipo,
                                              Long idDestinatario, String referencia) {
    String periodo = YearMonth.from(AppClock.now()).format(PERIODO_MENSUAL);
    return generar(origen, tipo, idDestinatario, normalizar(referencia) + "|" + periodo);
  }

  private static String normalizar(String valor) {
    return valor == null ? "" : valor.trim().toLowerCase();
  }
}
