package ar.edu.utn.frba.dds.logistica.main.infrastructure.impl;

import ar.edu.utn.frba.dds.logistica.main.infrastructure.IncentivosClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class IncentivosRestAdapter implements IncentivosClient {
  private final RestTemplate restTemplate;
  private final String donacionesServiceUri;

  public IncentivosRestAdapter(@Value("${services.incentivos.url}") String donacionesServiceUri, RestTemplate restTemplate) {
    this.donacionesServiceUri = donacionesServiceUri;
    this.restTemplate = restTemplate;
  }

  @Override
  public void donacionRecibida(Long id, String nombreDeLaEntidad){
    String path = "/donacion/" + id + "?nombreDeLaEntidad=" + nombreDeLaEntidad;
    String uri = this.donacionesServiceUri + path;
    try {
      restTemplate.put(uri, null);
    } catch (Exception e) {
      System.err.println("Error al comunicar con Incentivos Service: " + e.getMessage());
    }
  }
}
