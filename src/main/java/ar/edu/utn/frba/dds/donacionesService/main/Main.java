package ar.edu.utn.frba.dds.donacionesService.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "ar.edu.utn.frba.dds.donacionesService")
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}