package ar.edu.utn.frba.dds.incentivosService.main.services;

import ar.edu.utn.frba.dds.incentivosService.main.controllers.DifusionController;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.difusion.MensajeDifusion;
import ar.edu.utn.frba.dds.incentivosService.main.repositories.MensajeDifusionRepository;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class DifusionService {

  private final DifusionController difusionController;

  @Autowired
  private MensajeDifusionRepository repository;

  @Autowired
  private RestTemplate restTemplate;

  @Value("${n8n.webhook.url}")
  private String urlN8n;

  DifusionService(DifusionController difusionController) {
    this.difusionController = difusionController;
  }

  // Ciclo de vida del mensaje de obtencion de insignia
  public void difundirMensajeObtencionInsignia(MensajeDifusion mensaje) {
    try {
      System.out.println("Enviando insignia: " + mensaje.getNombreInsignia() + " a n8n.");

      HttpHeaders headers = new HttpHeaders();

      headers.setContentType(MediaType.APPLICATION_JSON);

      Map<String, String> body = new HashMap<>();
      body.put("nombreUsuario", mensaje.getNombreUsuario());
      body.put("nombreInsignia", mensaje.getNombreInsignia());
      body.put("tipoMision", mensaje.getTipoMision());

      HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

      restTemplate.postForObject(urlN8n, request, String.class);

      mensaje.setEstado(MensajeDifusion.EstadoMensaje.ENVIADO);
      System.out.println("Mensaje enviado exitosamente a n8n.");
    } catch (Exception e) {
      // Si falla sumamos un intento y seteamos su estado en PENDIENTE
      mensaje.setCantidadDeIntentos(mensaje.getCantidadDeIntentos() + 1);
      mensaje.setEstado(MensajeDifusion.EstadoMensaje.PENDIENTE);
      System.out.println("Error al enviar el mensaje a n8n. Intento número: " + mensaje.getCantidadDeIntentos());
      System.out.println("Motivo del error: " + e.getMessage());
    }
  }

}
