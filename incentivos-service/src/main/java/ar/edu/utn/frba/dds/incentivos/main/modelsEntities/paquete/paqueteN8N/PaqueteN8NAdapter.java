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
    long inicioMs = System.currentTimeMillis();
    String nombreInsignia = paquete.getMensajeJson() != null ? paquete.getMensajeJson().get("nombreInsignia") : null;
    String nombreUsuario = paquete.getMensajeJson() != null ? paquete.getMensajeJson().get("nombreUsuario") : null;

    if (urlN8n == null || urlN8n.isBlank() || urlN8n.contains("dummy-endpoint")) {
      String error = "N8N_WEBHOOK_URL no configurada";
      paquete.avisarEnvioFallido();
      paquete.marcarErrorConfiguracion(error);
      log.warn("[Flujo 8] [Difusion-n8n] {} para la insignia '{}' (usuario='{}').", error, nombreInsignia, nombreUsuario);
      throw new IllegalStateException(error);
    }

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    HttpEntity<Map<String, String>> request = new HttpEntity<>(paquete.getMensajeJson(), headers);

    try {
      log.info("[Flujo 8] [Difusion-n8n] Publicando logro en red social vía webhook n8n: usuario='{}', insignia='{}', url={}.",
          nombreUsuario, nombreInsignia, urlN8n);
      RespuestaPublicacion respuesta = restTemplate.postForObject(
          urlN8n, request, RespuestaPublicacion.class);
      paquete.marcarEnviadoConEvidencia(respuesta != null ? respuesta.evidenciaUrl() : null);
      log.info("[Flujo 8] [Difusion-n8n] Publicación automática en red social confirmada para usuario='{}', insignia='{}', evidencia='{}' en {} ms.",
          nombreUsuario, nombreInsignia, paquete.getEvidenciaUrl(), System.currentTimeMillis() - inicioMs);
    } catch (Exception e) {
      paquete.avisarEnvioFallido();
      paquete.marcarError(e.getMessage());
      log.warn("[Flujo 8] [Flujo Resiliencia] [Difusion-n8n] Error al publicar insignia '{}' (usuario='{}') en webhook n8n (intento={}, tiempo={} ms): {}",
          nombreInsignia, nombreUsuario, paquete.getCantidadDeIntentos(), System.currentTimeMillis() - inicioMs, e.getMessage());
      throw new RuntimeException("No se pudo enviar el paquete a n8n", e);
    }
  }

  @Override
  public Class<PaqueteN8N> tipoDePaqueteSoportado() {
    return PaqueteN8N.class;
  }
}
