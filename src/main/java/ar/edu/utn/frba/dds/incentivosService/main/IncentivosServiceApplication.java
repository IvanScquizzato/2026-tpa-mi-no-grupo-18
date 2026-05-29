package ar.edu.utn.frba.dds.incentivosService.main;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication(scanBasePackages = "ar.edu.utn.frba.dds.incentivosService")
@EnableScheduling // Habilita la ejecución de tareas programadas
public class IncentivosServiceApplication {
  @Bean
  public RestTemplate restTemplate() {
    return new RestTemplate();
  }

  public static void main(String[] args) {
    new SpringApplicationBuilder(IncentivosServiceApplication.class)
        .profiles("dev", "incentivos")
        .run(args);
  }
}
