package ar.edu.utn.frba.dds.logistica.main.infrastructure.impl;

import ar.edu.utn.frba.dds.logistica.main.infrastructure.DonacionesClient;
import ar.edu.utn.frba.dds.logistica.main.infrastructure.dtos.CambiarEstadoRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;

@Component
public class DonacionesRestAdapter implements DonacionesClient {
    private final RestTemplate restTemplate;
    private final String donacionesServiceUri;

    public DonacionesRestAdapter(RestTemplate restTemplate, @Value("${services.donaciones.url}") String donacionesServiceUri) {
        this.restTemplate = restTemplate;
        this.donacionesServiceUri = donacionesServiceUri;
    }

    @Override
    public void actualizarEstado(Long donacionId, String nuevoEstado, String motivo, String autor) {
        String path = "/donaciones/" + donacionId + "/estado";
        String uri = this.donacionesServiceUri + path;

        CambiarEstadoRequest request = new CambiarEstadoRequest(
            motivo,
            LocalDate.now(),
            nuevoEstado,
            autor
        );

        try {
            restTemplate.patchForObject(uri, request, Void.class);
        } catch (Exception e) {
            System.err.println("Error al comunicar con Donaciones Service: " + e.getMessage());
        }
    }
}
