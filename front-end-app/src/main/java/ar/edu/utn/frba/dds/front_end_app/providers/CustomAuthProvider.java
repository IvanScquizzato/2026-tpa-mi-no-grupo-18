package ar.edu.utn.frba.dds.front_end_app.providers;

import ar.edu.utn.frba.dds.front_end_app.dto.AuthResponseDTO;
import ar.edu.utn.frba.dds.front_end_app.utils.JwtClaimsReader;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class CustomAuthProvider implements AuthenticationProvider {

  private static final Logger log = LoggerFactory.getLogger(CustomAuthProvider.class);

  private final WebClient webClient;
  private final JwtClaimsReader jwtClaimsReader;
  private final String authServiceUrl;

  public CustomAuthProvider(
      JwtClaimsReader jwtClaimsReader,
      @Value("${auth.service.url}") String authServiceUrl
  ) {
    this.jwtClaimsReader = jwtClaimsReader;
    this.authServiceUrl = authServiceUrl;
    this.webClient = WebClient.builder().build();
  }

  @Override
  public Authentication authenticate(Authentication authentication) throws AuthenticationException {
    String username = authentication.getName();
    String password = authentication.getCredentials() != null ? authentication.getCredentials().toString() : "";
    log.info("[Flujo 1] Iniciando intento de autenticación en front-end-app para usuario '{}'.", username);

    try {
      Map<String, String> credentials = Map.of(
          "username", username,
          "password", password
      );

      log.debug("[Flujo 1] Enviando credenciales de '{}' hacia {}/auth.", username, authServiceUrl);
      // Llamar al microservicio de autenticación (POST http://localhost:8084/api/auth)
      AuthResponseDTO response = webClient.post()
          .uri(authServiceUrl + "/auth")
          .contentType(MediaType.APPLICATION_JSON)
          .bodyValue(credentials)
          .retrieve()
          .bodyToMono(AuthResponseDTO.class)
          .block();

      if (response == null || response.accessToken() == null) {
        log.warn("[Flujo 1] Respuesta inválida o sin accessToken desde autenticacion-service para usuario '{}'.", username);
        throw new BadCredentialsException("Respuesta inválida del servicio de autenticación");
      }

      // Decodificar claims del token para obtener rol, permisos e idUsuarioAuth
      Claims claims = jwtClaimsReader.leerClaims(response.accessToken());

      Object usuarioIdClaim = claims.get(JwtClaimsReader.CLAIM_USUARIO_ID);
      Long usuarioId = null;
      if (usuarioIdClaim instanceof Number num) {
        usuarioId = num.longValue();
      }

      // Guardar tokens JWT e idUsuarioAuth en la sesión HTTP para que WebApiCallerService y controllers los usen
      guardarTokensEnSesion(response.accessToken(), response.refreshToken(), usuarioId);

      List<GrantedAuthority> authorities = new ArrayList<>();

      // 1. Mapear el Rol con prefijo ROLE_ (convención de Spring Security para hasRole)
      String rol = claims.get(JwtClaimsReader.CLAIM_ROL, String.class);
      if (rol != null && !rol.isBlank()) {
        authorities.add(new SimpleGrantedAuthority("ROLE_" + rol));
      }

      // 2. Mapear los Permisos finos para hasAuthority
      List<?> permisos = claims.get(JwtClaimsReader.CLAIM_PERMISOS, List.class);
      if (permisos != null) {
        permisos.forEach(p -> authorities.add(new SimpleGrantedAuthority(p.toString())));
      }

      log.debug("[Flujo 1] Claims JWT decodificados para usuario '{}': usuarioId={}, rol={}, cantidadPermisos={}.",
          username, usuarioId, rol, permisos != null ? permisos.size() : 0);
      log.info("[Flujo 1] Inicio de sesión exitoso en front-end-app para usuario '{}' (usuarioId={}, rol={}).",
          username, usuarioId, rol);

      return new UsernamePasswordAuthenticationToken(username, password, authorities);

    } catch (BadCredentialsException e) {
      log.warn("[Flujo 1] [Flujo Error 1] Autenticación denegada para usuario '{}': {}", username, e.getMessage());
      throw e;
    } catch (Exception e) {
      log.warn("[Flujo 1] [Flujo Error 1] Fallo al autenticar usuario '{}' contra autenticacion-service: {}", username, e.getMessage());
      log.debug("[Flujo 1] [Flujo Error 1] Detalle del fallo de autenticación para usuario '{}':", username, e);
      throw new BadCredentialsException("Usuario o contraseña incorrectos", e);
    }
  }

  private void guardarTokensEnSesion(String accessToken, String refreshToken, Long usuarioId) {
    try {
      ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
      if (attributes != null) {
        HttpServletRequest request = attributes.getRequest();
        request.getSession().setAttribute("accessToken", accessToken);
        request.getSession().setAttribute("refreshToken", refreshToken);
        if (usuarioId != null) {
          request.getSession().setAttribute("idUsuarioAuth", usuarioId);
        }
        log.debug("[Flujo 1] Tokens JWT e idUsuarioAuth={} almacenados en la sesión HTTP.", usuarioId);
      } else {
        log.warn("[Flujo 1] No hay contexto ServletRequestAttributes activo; no se pudieron guardar los tokens en sesión para usuarioId={}.", usuarioId);
      }
    } catch (Exception e) {
      log.error("[Flujo 1] Error al guardar tokens JWT en sesión HTTP para usuarioId={}: {}", usuarioId, e.getMessage(), e);
    }
  }

  @Override
  public boolean supports(Class<?> authentication) {
    return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
  }
}
