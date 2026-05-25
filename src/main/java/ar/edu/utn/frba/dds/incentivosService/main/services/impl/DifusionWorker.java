package ar.edu.utn.frba.dds.incentivosService.main.services.impl;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.difusion.MensajeDifusion;
import ar.edu.utn.frba.dds.incentivosService.main.repositories.MensajeDifusionRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

@Service
public class DifusionWorker {

  @Autowired
  private MensajeDifusionRepository repository;

  @Autowired
  private RestTemplate restTemplate;

  @Value("${n8n.webhook.url}")
  private String urlN8n;

  @Scheduled(fixedDelay = 60000) // Ejecuta cada 60 segundos
  public void procesarMensajesPendientes() {
    List<MensajeDifusion> mensajesPendientes = repository.obtenerMensajesPendientes();

    if (!mensajesPendientes.isEmpty()) {
      System.out.println("[WORKER] Procesando " + mensajesPendientes.size() + " mensajes pendientes...");
      for (MensajeDifusion mensaje : mensajesPendientes) {
        try {
          // Simulo el envio de mensaje
          // Aca en realidad tendria que ir el post hacie n8n
          // System.out.println("[WORKER] Enviando a n8n insignia " +
          // mensaje.getNombreInsignia() + " al usuario " + mensaje.getNombreUsuario());
          System.out.println("[WORKER] Enviando mensaje a n8n");
          HttpHeaders headers = new HttpHeaders();
          headers.setContentType(MediaType.APPLICATION_JSON);

          Map<String, String> body = new HashMap<>();
          body.put("nombreUsuario", mensaje.getNombreUsuario());
          body.put("nombreInsignia", mensaje.getNombreInsignia());
          body.put("tipoMision", mensaje.getTipoMision());

          HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

          restTemplate.postForObject(urlN8n, request, String.class);

          // Si el envio es exitoso, actualizo el estado del mensaje
          mensaje.setEstado(MensajeDifusion.EstadoMensaje.ENVIADO);
          System.out.println("[WORKER] Mensaje enviado exitosamente");
        } catch (Exception e) {
          // Si llega a fallar sumamos un intento
          mensaje.setCantidadDeIntentos(mensaje.getCantidadDeIntentos() + 1);
          System.out.println("[WORKER] Error al enviar mensaje: " + e.getMessage());
        }
      }
    } else {
      System.out.println("[WORKER] No hay mensajes pendientes para procesar");
    }
  }
}
