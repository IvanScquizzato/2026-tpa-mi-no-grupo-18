package ar.edu.utn.frba.dds.front_end_app.config;

import jakarta.servlet.http.HttpSession;
import java.security.Principal;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeFailureException;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

/**
 * Handshake de {@code /ws-incentivos}: la identidad del {@code Principal} es el
 * {@code idUsuarioAuth} guardado en la sesión HTTP al iniciar sesión.
 *
 * <p>Sin sesión autenticada de donante se rechaza el handshake, así una conexión anónima no
 * puede suscribirse a {@code /user/queue/incentivos}.</p>
 */
public class IdUsuarioAuthHandshakeHandler extends DefaultHandshakeHandler {

  public static final String ATRIBUTO_ID_USUARIO_AUTH = "idUsuarioAuth";

  private static final Logger log =
      LoggerFactory.getLogger(IdUsuarioAuthHandshakeHandler.class);

  @Override
  protected Principal determineUser(
      ServerHttpRequest request,
      WebSocketHandler wsHandler,
      Map<String, Object> attributes) {
    Object idUsuarioAuth = idUsuarioAuthDeLaSesion(request);
    if (idUsuarioAuth == null) {
      log.debug("Handshake de incentivos rechazado: la sesión no tiene idUsuarioAuth");
      throw new HandshakeFailureException(
          "La actualización de incentivos requiere una sesión autenticada");
    }
    return () -> idUsuarioAuth.toString();
  }

  private static Object idUsuarioAuthDeLaSesion(ServerHttpRequest request) {
    if (request instanceof ServletServerHttpRequest servletRequest) {
      HttpSession session = servletRequest.getServletRequest().getSession(false);
      if (session != null) {
        return session.getAttribute(ATRIBUTO_ID_USUARIO_AUTH);
      }
    }
    return null;
  }
}
