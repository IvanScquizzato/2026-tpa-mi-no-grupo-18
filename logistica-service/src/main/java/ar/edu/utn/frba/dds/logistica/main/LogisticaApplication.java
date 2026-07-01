package ar.edu.utn.frba.dds.logisticaService.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
@ComponentScan(basePackages = "ar.edu.utn.frba.dds.logisticaService")
@EnableAsync
@EnableScheduling
public class LogisticaApplication {
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
    public static void main(String[] args) {
        System.setProperty("spring.profiles.active", "logistica");
        SpringApplication.run(LogisticaApplication.class, args);
    }
}
