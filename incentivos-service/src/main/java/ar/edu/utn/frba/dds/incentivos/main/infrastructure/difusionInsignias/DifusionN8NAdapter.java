package ar.edu.utn.frba.dds.incentivos.main.infrastructure.difusionInsignias;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.difusion.MensajeDifusion;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class DifusionN8NAdapter implements DifusionAdapter {
  @Autowired
  private RestTemplate restTemplate;

  @Value("${n8n.webhook.url}")
  private String urlN8n;
  @Override
  public void difundir(MensajeDifusion mensaje){
    HttpHeaders headers = new HttpHeaders();

    headers.setContentType(MediaType.APPLICATION_JSON);

    Map<String, String> body = new HashMap<>();
    body.put("nombreUsuario", mensaje.getNombreUsuario());
    body.put("nombreInsignia", mensaje.getNombreInsignia());
    body.put("tipoMision", mensaje.getTipoMision());

    HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

    restTemplate.postForObject(urlN8n, request, String.class);
  }
}
