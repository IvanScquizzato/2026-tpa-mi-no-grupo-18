package ar.edu.utn.frba.dds.logistica.main.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {
  @Bean
  public RestTemplate restTemplate() {
    // Usamos HttpComponents para soportar el método PATCH correctamente
    return new RestTemplate(new HttpComponentsClientHttpRequestFactory());
  }
}
