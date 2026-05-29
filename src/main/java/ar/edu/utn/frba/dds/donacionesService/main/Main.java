package ar.edu.utn.frba.dds.donacionesService.main;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"ar.edu.utn.frba.dds.donacionesService", "ar.edu.utn.frba.dds.notificacionService"})
@EnableScheduling
public class Main {
    public static void main(String[] args) {
        new SpringApplicationBuilder(Main.class)
            .profiles("dev", "donaciones")
            .run(args);
    }
}