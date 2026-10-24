package ar.edu.utn.frba.dds.common.messaging;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@ConditionalOnBean(RestTemplate.class)
public class RestApiCallerService {
  private final RestTemplate restTemplate;
  private final GeneradorAccessTokenServicios generadorAccessTokenServicios;

  public RestApiCallerService(RestTemplate restTemplate, GeneradorAccessTokenServicios generadorAccessTokenServicios) {
    this.restTemplate = restTemplate;
    this.generadorAccessTokenServicios = generadorAccessTokenServicios;
  }

  private HttpHeaders crearHeadersConAuth() {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    String accessToken = generadorAccessTokenServicios.generarAccessToken();
    headers.setBearerAuth(accessToken);
    return headers;
  }

  public <T> T get(String url, Class<T> responseType){
    HttpEntity<Void> entity = new HttpEntity<>(crearHeadersConAuth());
    return restTemplate.exchange(url, HttpMethod.GET, entity, responseType).getBody();
  }

  public <T> T post(String url, Object request, Class<T> responseType){
    HttpEntity<Object> entity = new HttpEntity<>(request, crearHeadersConAuth());
    return restTemplate.exchange(url, HttpMethod.POST, entity, responseType).getBody();
  }

  public void put(String url, Object request){
    HttpEntity<Object> entity = new HttpEntity<>(request, crearHeadersConAuth());
    restTemplate.exchange(url, HttpMethod.PUT, entity, Void.class);
  }

  public <T> T patch(String url, Object request, Class<T> responseType){
    HttpEntity<Object> entity = new HttpEntity<>(request, crearHeadersConAuth());
    return restTemplate.exchange(url, HttpMethod.PATCH, entity, responseType).getBody();
  }

}

