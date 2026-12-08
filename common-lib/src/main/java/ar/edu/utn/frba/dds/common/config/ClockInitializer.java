package ar.edu.utn.frba.dds.common.config;

import java.time.Clock;
import org.springframework.stereotype.Component;

@Component
public class ClockInitializer {
  public ClockInitializer(Clock clock) {
    AppClock.setClock(clock);
  }
}
