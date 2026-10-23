package ar.edu.utn.frba.dds.common.messaging;

import ar.edu.utn.frba.dds.common.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class RestApiCallerService {
  private final RestTemplate restTemplate;
  private final String serviceRole;
  private final String serviceUsername;
  private final JwtUtil jwtUtil;


  public RestApiCallerService(RestTemplate restTemplate, @Value("${service.role}") String serviceRole, @Value("${service.username}") String serviceUsername, JwtUtil jwtUtil) {
    this.restTemplate = restTemplate;
    this.serviceRole = serviceRole;
    this.serviceUsername = serviceUsername;
    this.jwtUtil = jwtUtil;
  }

  public <T> T get(String url, Class<T> responseType){
    String accessToken = generarAccessToken();
    return restTemplate.getForEntity(url, responseType).getBody();
  }
  public <T> T post(String url,Object request, Class<T> responseType){
    String accessToken = generarAccessToken();
    return restTemplate.postForEntity(url,request, responseType).getBody();
  }
  public void put(String url,Object request){
    String accessToken = generarAccessToken();
    restTemplate.put(url,request);
  }
  public <T> T patch(String url,Object request, Class<T> responseType){
    String accessToken = generarAccessToken();
    return restTemplate.patchForObject(url,request, responseType);
  }
  private String generarAccessToken(){
    return jwtUtil.generarAccessToken(serviceUsername, serviceRole, List.of());
  }
}

