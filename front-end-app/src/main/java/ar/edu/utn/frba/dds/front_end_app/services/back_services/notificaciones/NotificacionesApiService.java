package ar.edu.utn.frba.dds.front_end_app.services.back_services.notificaciones;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class NotificacionesApiService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionesApiService.class);
    private final String notificacionesServiceUrl;
    private final WebClient webClient;

    public NotificacionesApiService(
            @Value("${notificaciones.service.url:http://localhost:8082}") String notificacionesServiceUrl) {
        this.notificacionesServiceUrl = notificacionesServiceUrl;
        this.webClient = WebClient.builder().build();
    }
}
