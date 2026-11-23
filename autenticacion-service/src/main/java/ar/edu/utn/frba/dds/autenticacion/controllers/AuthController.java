package ar.edu.utn.frba.dds.autenticacion.controllers;

import ar.edu.utn.frba.dds.autenticacion.dto.AuthResponseDTO;
import ar.edu.utn.frba.dds.autenticacion.dto.RefreshRequest;
import ar.edu.utn.frba.dds.autenticacion.dto.RegistroUsuarioDTO;
import ar.edu.utn.frba.dds.autenticacion.dto.TokenResponse;
import ar.edu.utn.frba.dds.autenticacion.dto.UsuarioResponseDTO;
import ar.edu.utn.frba.dds.autenticacion.modelEntities.Usuario;
import ar.edu.utn.frba.dds.autenticacion.services.LoginService;
import ar.edu.utn.frba.dds.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.common.security.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
  private static final Logger log = LoggerFactory.getLogger(AuthController.class);
  private final LoginService loginService;
  private final JwtUtil jwtUtil;

  //RECIBIMOS DESDE EL AUTH PROVIDER DEL FRONTEND APP, UN JWT donde en el body se envia el user y password
  @PostMapping
  public ResponseEntity<AuthResponseDTO> loginApi(@RequestBody Map<String, String> credentials) {
    String username = credentials != null ? credentials.get("username") : null;
    try {
      String password = credentials != null ? credentials.get("password") : null;
      log.info("[Flujo 1] Solicitud de inicio de sesión recibida en autenticacion-service para usuario '{}'.", username);

      // Validación básica de credenciales
      if (username == null || username.trim().isEmpty() ||
          password == null || password.trim().isEmpty()) {
        log.warn("[Flujo 1] [Flujo Error 1] Inicio de sesión rechazado: username o password vacíos (username='{}').", username);
        return ResponseEntity.badRequest().build();
      }
      // Autenticar usuario usando el LoginService
      Usuario usuario = loginService.autenticarUsuario(username, password);

      // Generar tokens
      String accessToken = loginService.generarAccessToken(usuario);
      String refreshToken = loginService.generarRefreshToken(username);
      String rolNombre = (usuario.getRol() != null && usuario.getRol().getTipoRol() != null)
          ? usuario.getRol().getTipoRol().name()
          : "SIN_ROL";
      log.debug("[Flujo 1] Tokens JWT (access y refresh) emitidos para usuario '{}' (usuarioId={}, rol={}).",
          username, usuario.getId(), rolNombre);
      AuthResponseDTO response = AuthResponseDTO.builder()
          .accessToken(accessToken)
          .refreshToken(refreshToken)
          .build();

      log.info("[Flujo 1] Autenticación exitosa para usuario '{}' (usuarioId={}, rol={}).",
          username, usuario.getId(), rolNombre);

      return ResponseEntity.ok(response);
    } catch (ResourceNotFoundException e) {
      log.warn("[Flujo 1] [Flujo Error 1] Autenticación rechazada para usuario '{}': {}.", username, e.getMessage());
      return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    } catch (Exception e) {
      log.error("[Flujo 1] Error inesperado al autenticar usuario '{}': {}", username, e.getMessage(), e);
      return ResponseEntity.badRequest().build();
    }
  }

  @PostMapping("/refresh")
  public ResponseEntity<TokenResponse> refresh(@RequestBody RefreshRequest request) {
    try {
      Claims claims = jwtUtil.parsearClaims(request.refreshToken());

      // Validar que el token sea de tipo refresh
      if (!JwtUtil.TYPE_REFRESH.equals(claims.get(JwtUtil.CLAIM_TYPE))) {
        log.warn("[Flujo Error 1] Refresh rechazado (HTTP 400): el token recibido no es de tipo refresh.");
        return ResponseEntity.badRequest().build();
      }

      String username = claims.getSubject();
      String newAccessToken = loginService.generarAccessTokenPorUsername(username);
      TokenResponse response = new TokenResponse(newAccessToken, request.refreshToken());
      log.debug("[Flujo Error 1] Nuevo access token emitido mediante refresh token para usuario '{}'.", username);

      return ResponseEntity.ok(response);
    }
    catch (ExpiredJwtException e) {
      log.warn("[Flujo Error 1] Refresh rechazado (HTTP 401): refresh token expirado ({}).", e.getMessage());
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build(); // <-- Esto devuelve un 401
    }
    catch (Exception e) {
      log.warn("[Flujo Error 1] Refresh rechazado (HTTP 400): token inválido ({}).", e.getMessage());
      return ResponseEntity.badRequest().build();
    }
  }

  @PostMapping("/register")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'DONACIONES_SERVICE')")
  public ResponseEntity<?> registerApi(@RequestBody RegistroUsuarioDTO request) {
    try {
      if (request.username() == null || request.username().trim().isEmpty() ||
          request.password() == null || request.password().trim().isEmpty()) {
        log.warn("[Flujo Error 2] Registro de usuario rechazado (HTTP 400): username o password vacíos.");
        return ResponseEntity.badRequest().body(Map.of("error", "El nombre de usuario y contraseña son requeridos"));
      }

      UsuarioResponseDTO usuarioCreado = loginService.registrarUsuario(request);
      log.info("Nuevo usuario registrado: {} con rol {}", usuarioCreado.username(), usuarioCreado.rol());
      return ResponseEntity.status(HttpStatus.CREATED).body(usuarioCreado);
    } catch (IllegalArgumentException e) {
      log.warn("[Flujo Error 2] Registro de usuario rechazado (HTTP 409) para username='{}': {}", request.username(), e.getMessage());
      return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
    } catch (Exception e) {
      log.error("Error al registrar usuario: {}", e.getMessage());
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("error", "Error interno al procesar el registro"));
    }
  }

  @PostMapping("/register/batch")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'DONACIONES_SERVICE')")
  public ResponseEntity<?> registerBatchApi(@RequestBody List<RegistroUsuarioDTO> requests) {
    long inicioMs = System.currentTimeMillis();
    int cantidadRecibida = requests != null ? requests.size() : 0;
    log.info("[Flujo 1] Solicitud POST /api/auth/register/batch recibida con {} usuarios.", cantidadRecibida);
    try {
      List<UsuarioResponseDTO> creados = loginService.registrarUsuariosBatch(requests);
      long duracionMs = System.currentTimeMillis() - inicioMs;
      log.info("[Flujo 1] Endpoint /api/auth/register/batch completado: {} usuarios devueltos en {} ms.",
          creados.size(), duracionMs);
      return ResponseEntity.status(HttpStatus.CREATED).body(creados);
    } catch (Exception e) {
      long duracionMs = System.currentTimeMillis() - inicioMs;
      log.error("[Flujo 1] Error al registrar lote de {} usuarios ({} ms): {}",
          cantidadRecibida, duracionMs, e.getMessage(), e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("error", "Error interno al procesar el registro por lotes"));
    }
  }
}
