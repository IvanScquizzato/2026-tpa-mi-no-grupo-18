package ar.edu.utn.frba.dds.common.config;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {
  @Value("${APP_TIEMPO_FALSO:#{null}}")
  private String tiempoFalso;

  @Bean
  public Clock clock() {
    ZoneId zona = ZoneId.of("America/Argentina/Buenos_Aires");

    if (tiempoFalso != null && !tiempoFalso.isBlank()) {
      LocalDateTime fechaSimulada = LocalDateTime.parse(tiempoFalso);
      return Clock.fixed(fechaSimulada.atZone(zona).toInstant(), zona);
    }

    return Clock.system(zona);
  }
}
