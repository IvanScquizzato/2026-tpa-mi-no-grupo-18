package ar.edu.utn.frba.dds.donacionesService.main.infrastructure.impl;

import ar.edu.utn.frba.dds.donacionesService.main.infrastructure.LogisticaClient;
import ar.edu.utn.frba.dds.donacionesService.main.services.impl.dto.DonacionAsignadaRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;

@Component
public class LogisticaRestAdapter implements LogisticaClient {
  private final RestTemplate restTemplate;
  private final String logisticaServiceUri;
  int intentosMaximos = 3;

  public LogisticaRestAdapter (RestTemplate restTemplate, @Value("${services.logistica.url}") String logisticaServiceUri){
    this.restTemplate = restTemplate;
    this.logisticaServiceUri = logisticaServiceUri;
  }

  @Override
  public void donacionAsignada(Long idDonacion, Long idDonante, String subcategoriaDonacion, Double cantidad, LocalDate fechaVencimiento, String razonSocialEntidad, Long idEntidad, String direccionEntidad, Double latitud, Double longitud){
    String crearDonacionAsignada = "/recepcion/asignacion";
    String uri = this.logisticaServiceUri + crearDonacionAsignada;

    int intentosActuales = 0;
    long tiempoDeEspera = 1000; // en ms, equivalente a un seg

    while (intentosActuales < intentosMaximos){
      try{
        // El orden de AllArgsConstructor en el DTO es:
        // donacionId, donanteId, subcategoria, cantidad, fechaVencimiento, entidadId, razonSocialEntidad, direccionEntidad, latitudDestino, longitudDestino
        DonacionAsignadaRequest donacion = new DonacionAsignadaRequest(
                idDonacion, 
                idDonante, 
                subcategoriaDonacion, 
                cantidad, 
                fechaVencimiento, 
                idEntidad, 
                razonSocialEntidad, 
                direccionEntidad, 
                latitud, 
                longitud
        );
        restTemplate.postForEntity(uri, donacion, Void.class);
        break;
      }catch (HttpServerErrorException e){
        intentosActuales++;
        if(intentosActuales == intentosMaximos){
          throw e;
        }
        try {
          Thread.sleep(tiempoDeEspera);
        } catch (InterruptedException ie){
          Thread.currentThread().interrupt();
          throw new RuntimeException("Hilo interrumpido durante el reintento", ie);
        }
        tiempoDeEspera *=2;
      } catch (HttpClientErrorException e){
        throw e;
      } catch (RuntimeException e){
        System.err.println("Error de comunicacion con Logistica service" + e.getMessage());
        break;
      }
    }
  }
}
