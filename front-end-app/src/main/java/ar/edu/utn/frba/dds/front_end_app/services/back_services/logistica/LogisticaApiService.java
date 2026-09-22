package ar.edu.utn.frba.dds.front_end_app.services.back_services.logistica;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class LogisticaApiService {

    private static final Logger log = LoggerFactory.getLogger(LogisticaApiService.class);
    private final String logisticaServiceUrl;
    private final WebClient webClient;

    public LogisticaApiService(
            @Value("${logistica.service.url:http://localhost:8083/logistica-service}") String logisticaServiceUrl) {
        this.logisticaServiceUrl = logisticaServiceUrl;
        this.webClient = WebClient.builder().build();
    }
}
