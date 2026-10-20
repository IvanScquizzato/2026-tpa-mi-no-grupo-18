package ar.edu.utn.frba.dds.logistica.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ComponentScan(basePackages = {"ar.edu.utn.frba.dds.logistica", "ar.edu.utn.frba.dds.common"})
@EnableAsync
@EnableScheduling
public class LogisticaApplication {

    public static void main(String[] args) {
        System.setProperty("spring.profiles.active", "logistica");
        SpringApplication.run(LogisticaApplication.class, args);
    }
}

