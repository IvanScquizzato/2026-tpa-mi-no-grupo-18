package ar.edu.utn.frba.dds.front_end_app.services.back_services.incentivos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class IncentivosApiService {

    private static final Logger log = LoggerFactory.getLogger(IncentivosApiService.class);
    private final String incentivosServiceUrl;
    private final WebClient webClient;

    public IncentivosApiService(
            @Value("${incentivos.service.url:http://localhost:8081}") String incentivosServiceUrl) {
        this.incentivosServiceUrl = incentivosServiceUrl;
        this.webClient = WebClient.builder().build();
    }
}
