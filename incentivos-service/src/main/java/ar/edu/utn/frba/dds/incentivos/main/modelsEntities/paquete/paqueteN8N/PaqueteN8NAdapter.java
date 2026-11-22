package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.paqueteN8N;


import ar.edu.utn.frba.dds.incentivos.main.dtos.RespuestaPublicacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.IPaqueteAdapter;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
public class PaqueteN8NAdapter implements IPaqueteAdapter<PaqueteN8N> {
  private final RestTemplate restTemplate;
  private final String urlN8n;

  public PaqueteN8NAdapter(
      RestTemplate restTemplate,
      @Value("${n8n.webhook.url:}") String urlN8n) {
    this.restTemplate = restTemplate;
    this.urlN8n = urlN8n;
  }

  @Override
  public void enviar(PaqueteN8N paquete) {
    if (urlN8n == null || urlN8n.isBlank() || urlN8n.contains("dummy-endpoint")) {
      String error = "N8N_WEBHOOK_URL no configurada";
      paquete.avisarEnvioFallido();
      paquete.marcarErrorConfiguracion(error);
      log.warn("{} para la insignia {}", error, paquete.getMensajeJson().get("nombreInsignia"));
      throw new IllegalStateException(error);
    }

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    HttpEntity<Map<String, String>> request = new HttpEntity<>(paquete.getMensajeJson(), headers);

    try {
      log.info("Enviando insignia {} a n8n", paquete.getMensajeJson().get("nombreInsignia"));
      RespuestaPublicacion respuesta = restTemplate.postForObject(
          urlN8n, request, RespuestaPublicacion.class);
      paquete.marcarEnviadoConEvidencia(respuesta != null ? respuesta.evidenciaUrl() : null);
      log.info("Insignia publicada. Evidencia: {}", paquete.getEvidenciaUrl());
    } catch (Exception e) {
      paquete.avisarEnvioFallido();
      paquete.marcarError(e.getMessage());
      log.warn(
          "Error al enviar el paquete a n8n (intento {}): {}",
          paquete.getCantidadDeIntentos(),
          e.getMessage());
      throw new RuntimeException("No se pudo enviar el paquete a n8n", e);
    }
  }

  @Override
  public Class<PaqueteN8N> tipoDePaqueteSoportado() {
    return PaqueteN8N.class;
  }
}
