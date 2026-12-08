package ar.edu.utn.frba.dds.common.config;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import lombok.Setter;

public class AppClock {
  private static final Clock RELOJ_POR_DEFECTO = Clock.system(ZoneId.of("America/Argentina/Buenos_Aires"));

  @Setter
  private static Clock clock = RELOJ_POR_DEFECTO;

  public static LocalDateTime now() {
    return LocalDateTime.now(clock);
  }

  /** Vuelve al reloj del sistema, deshaciendo cualquier setClock previo. */
  public static void reset() {
    clock = RELOJ_POR_DEFECTO;
  }
}
