package ar.edu.utn.frba.dds.common.config;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import lombok.Setter;

public class AppClock {
  @Setter
  private static Clock clock = Clock.system(ZoneId.of("America/Argentina/Buenos_Aires"));

  public static LocalDateTime now() {
    return LocalDateTime.now(clock);
  }
}
