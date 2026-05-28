package ar.edu.utn.frba.dds.notificacionService.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "ar.edu.utn.frba.dds.notificacionService")
public class NotificacionMain {
    public static void main(String[] args) {
        SpringApplication.run(NotificacionMain.class, args);
    }
}
