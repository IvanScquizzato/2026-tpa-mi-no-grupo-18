package ar.edu.utn.frba.dds.front_end_app.config;

import jakarta.servlet.http.HttpSession;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

/**
 * Rechaza el acceso anónimo a {@code /ws-incentivos} antes de abrir cualquier transporte
 * SockJS.
 *
 * <p>En SockJS los transportes xhr no pasan por {@link IdUsuarioAuthHandshakeHandler}
 * (solo el upgrade a WebSocket lo hace), por lo que sin este interceptor una conexión
 * anónima abriría el transporte aunque nunca pueda recibir un evento de usuario. Acá se
 * corta con 401 para dejar el rechazo explícito.</p>
 */
public class IdUsuarioAuthHandshakeInterceptor implements HandshakeInterceptor {

  private static final Logger log =
      LoggerFactory.getLogger(IdUsuarioAuthHandshakeInterceptor.class);

  @Override
  public boolean beforeHandshake(
      ServerHttpRequest request,
      ServerHttpResponse response,
      WebSocketHandler wsHandler,
      Map<String, Object> attributes) {
    if (idUsuarioAuthDeLaSesion(request) != null) {
      return true;
    }

    log.debug("Handshake de incentivos rechazado: la sesión no tiene idUsuarioAuth");
    response.setStatusCode(HttpStatus.UNAUTHORIZED);
    return false;
  }

  @Override
  public void afterHandshake(
      ServerHttpRequest request,
      ServerHttpResponse response,
      WebSocketHandler wsHandler,
      Exception exception) {
    // Sin acciones posteriores al handshake.
  }

  private static Object idUsuarioAuthDeLaSesion(ServerHttpRequest request) {
    if (request instanceof ServletServerHttpRequest servletRequest) {
      HttpSession session = servletRequest.getServletRequest().getSession(false);
      if (session != null) {
        return session.getAttribute(IdUsuarioAuthHandshakeHandler.ATRIBUTO_ID_USUARIO_AUTH);
      }
    }
    return null;
  }
}
