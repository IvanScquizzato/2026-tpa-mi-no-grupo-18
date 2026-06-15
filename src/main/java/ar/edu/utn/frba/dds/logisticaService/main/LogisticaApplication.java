package ar.edu.utn.frba.dds.logisticaService.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "ar.edu.utn.frba.dds.logisticaService")
public class LogisticaApplication {
    public static void main(String[] args) {
        System.setProperty("spring.profiles.active", "logistica");
        SpringApplication.run(LogisticaApplication.class, args);
    }
}
