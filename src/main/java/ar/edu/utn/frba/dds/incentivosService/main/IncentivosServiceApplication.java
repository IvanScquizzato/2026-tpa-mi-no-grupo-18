package ar.edu.utn.frba.dds.incentivosService.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "ar.edu.utn.frba.dds.incentivosService")
@EnableScheduling // Habilita la ejecución de tareas programadas
public class IncentivosServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(IncentivosServiceApplication.class, args);
  }
}
