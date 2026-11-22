package ar.edu.utn.frba.dds.front_end_app.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

class IdUsuarioAuthHandshakeInterceptorTest {

  private final IdUsuarioAuthHandshakeInterceptor interceptor =
      new IdUsuarioAuthHandshakeInterceptor();

  @Test
  @DisplayName("Deja pasar el handshake cuando la sesión tiene idUsuarioAuth")
  void dejaPasarConSesionAutenticada() {
    MockHttpServletRequest request = new MockHttpServletRequest();
    MockHttpSession session = new MockHttpSession();
    session.setAttribute("idUsuarioAuth", 2L);
    request.setSession(session);

    boolean permitido = interceptor.beforeHandshake(
        new ServletServerHttpRequest(request),
        new ServletServerHttpResponse(new MockHttpServletResponse()),
        new TextWebSocketHandler(),
        new HashMap<>());

    assertTrue(permitido);
  }

  @Test
  @DisplayName("Rechaza con 401 cuando no hay sesión")
  void rechazaSinSesion() {
    MockHttpServletResponse servletResponse = new MockHttpServletResponse();

    boolean permitido = interceptor.beforeHandshake(
        new ServletServerHttpRequest(new MockHttpServletRequest()),
        new ServletServerHttpResponse(servletResponse),
        new TextWebSocketHandler(),
        new HashMap<>());

    assertFalse(permitido);
    assertEquals(HttpStatus.UNAUTHORIZED.value(), servletResponse.getStatus());
  }
}
