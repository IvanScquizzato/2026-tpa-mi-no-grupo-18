package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.paqueteN8N;


import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.IPaqueteAdapter;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
public class PaqueteN8NAdapter implements IPaqueteAdapter<PaqueteN8N> {
  @Autowired
  private RestTemplate restTemplate;

  @Value("${n8n.webhook.url}")
  private String urlN8n;

  @Override
  public void enviar(PaqueteN8N paquete) {
    long inicioMs = System.currentTimeMillis();
    HttpHeaders headers = new HttpHeaders();

    headers.setContentType(MediaType.APPLICATION_JSON);

    HttpEntity<Map<String, String>> request = new HttpEntity<>(paquete.getMensajeJson(), headers);
    String nombreInsignia = paquete.getMensajeJson() != null ? paquete.getMensajeJson().get("nombreInsignia") : null;
    String nombreUsuario = paquete.getMensajeJson() != null ? paquete.getMensajeJson().get("nombreUsuario") : null;
    try{
      log.info("[Flujo 8] [Difusion-n8n] Publicando logro en red social vía webhook n8n: usuario='{}', insignia='{}', url={}.",
          nombreUsuario, nombreInsignia, urlN8n);
      restTemplate.postForObject(urlN8n, request, String.class);
      paquete.marcarComoEnviado();
      log.info("[Flujo 8] [Difusion-n8n] Publicación automática en red social confirmada para usuario='{}', insignia='{}' en {} ms.",
          nombreUsuario, nombreInsignia, System.currentTimeMillis() - inicioMs);
    }
    catch (Exception e){
      paquete.avisarEnvioFallido();
      log.warn("[Flujo 8] [Flujo Resiliencia] [Difusion-n8n] Error al publicar insignia '{}' (usuario='{}') en webhook n8n (intento={}, tiempo={} ms): {}",
          nombreInsignia, nombreUsuario, paquete.getCantidadDeIntentos(), System.currentTimeMillis() - inicioMs, e.getMessage());
    }
  }

  @Override
  public Class<PaqueteN8N> tipoDePaqueteSoportado() {
    return PaqueteN8N.class;
  }
}
