package ar.edu.utn.frba.dds.front_end_app.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.Principal;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.socket.server.HandshakeFailureException;

class IdUsuarioAuthHandshakeHandlerTest {

  private final IdUsuarioAuthHandshakeHandler handler = new IdUsuarioAuthHandshakeHandler();

  @Test
  @DisplayName("Usa el idUsuarioAuth de la sesión como Principal")
  void usaIdUsuarioAuthDeLaSesion() {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setSession(sesionConIdUsuarioAuth(42L));

    Principal principal = determinarUsuario(request);

    assertEquals("42", principal.getName());
  }

  @Test
  @DisplayName("Rechaza el handshake sin sesión")
  void rechazaSinSesion() {
    MockHttpServletRequest request = new MockHttpServletRequest();

    assertThrows(HandshakeFailureException.class, () -> determinarUsuario(request));
  }

  @Test
  @DisplayName("Rechaza el handshake si la sesión no tiene idUsuarioAuth")
  void rechazaSesionSinIdUsuarioAuth() {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setSession(new MockHttpSession());

    assertThrows(HandshakeFailureException.class, () -> determinarUsuario(request));
  }

  private Principal determinarUsuario(MockHttpServletRequest request) {
    return handler.determineUser(
        new ServletServerHttpRequest(request),
        new TextWebSocketHandler(),
        Map.of());
  }

  private static MockHttpSession sesionConIdUsuarioAuth(Long idUsuarioAuth) {
    MockHttpSession session = new MockHttpSession();
    session.setAttribute("idUsuarioAuth", idUsuarioAuth);
    return session;
  }
}
