package ar.edu.utn.frba.dds.common.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@ConditionalOnBean(RestTemplate.class)
public class RestApiCallerService {
  private static final Logger log = LoggerFactory.getLogger(RestApiCallerService.class);
  private final RestTemplate restTemplate;
  private final GeneradorAccessTokenServicios generadorAccessTokenServicios;

  public RestApiCallerService(RestTemplate restTemplate, GeneradorAccessTokenServicios generadorAccessTokenServicios) {
    this.restTemplate = restTemplate;
    this.generadorAccessTokenServicios = generadorAccessTokenServicios;
  }

  public <T> T get(String url, Class<T> responseType){
    return exchange(url, HttpMethod.GET,null,responseType).getBody();

  }
  public <T> T post(String url,Object request, Class<T> responseType){
    return exchange(url, HttpMethod.POST,request,responseType).getBody();
  }
  public void put(String url,Object request){
    exchange(url, HttpMethod.PUT,request,Void.class);
  }
  public <T> T patch(String url,Object request, Class<T> responseType){
    return exchange(url, HttpMethod.PATCH,request,responseType).getBody();
  }
  private <T> ResponseEntity<T> exchange(String url, HttpMethod method, Object requestBody, Class<T> responseType){
    long inicioMs = System.currentTimeMillis();
    String accessToken = generadorAccessTokenServicios.generarAccessToken();

    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(accessToken);
    headers.setContentType(MediaType.APPLICATION_JSON);

    HttpEntity<Object> requestEntity = new HttpEntity<>(requestBody, headers);

    try {
      ResponseEntity<T> response = restTemplate.exchange(
          url,
          method,
          requestEntity,
          responseType
      );
      log.debug("[Flujo Resiliencia] [InterService-HTTP] {} {} -> HTTP {} en {} ms.",
          method, url, response.getStatusCode().value(), System.currentTimeMillis() - inicioMs);
      return response;
    } catch (Exception e) {
      log.warn("[Flujo Resiliencia] [InterService-HTTP] Fallo en invocación {} {} tras {} ms ({}): {}",
          method, url, System.currentTimeMillis() - inicioMs,
          e.getClass().getSimpleName(), e.getMessage());
      throw e;
    }
  }

}
