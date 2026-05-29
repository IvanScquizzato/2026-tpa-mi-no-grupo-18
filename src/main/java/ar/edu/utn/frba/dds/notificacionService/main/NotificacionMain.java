package ar.edu.utn.frba.dds.notificacionService.main;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

@SpringBootApplication(scanBasePackages = "ar.edu.utn.frba.dds.notificacionService")
public class NotificacionMain {
    public static void main(String[] args) {
        new SpringApplicationBuilder(NotificacionMain.class)
            .profiles("dev", "notificaciones")
            .run(args);
    }
}
