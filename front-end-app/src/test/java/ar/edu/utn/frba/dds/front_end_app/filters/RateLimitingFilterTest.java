package ar.edu.utn.frba.dds.front_end_app.filters;

import ar.edu.utn.frba.dds.front_end_app.config.RateLimitingConfig;
import jakarta.servlet.ServletException;
import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RateLimitingFilterTest {

    private RateLimitingConfig config;
    private RateLimitingFilter filter;

    @BeforeEach
    void setUp() {
        config = new RateLimitingConfig();
        filter = new RateLimitingFilter(config);
    }

    @Test
    @DisplayName("Ruta de Login permite exactamente 5 peticiones y bloquea la 6ta con HTTP 429")
    void testAuthRouteRateLimiting() throws ServletException, IOException {
        String testIp = "192.168.1.100";

        // Primeras 5 peticiones deben pasar
        for (int i = 1; i <= 5; i++) {
            MockHttpServletRequest request = new MockHttpServletRequest("POST", "/login");
            request.setRemoteAddr(testIp);
            MockHttpServletResponse response = new MockHttpServletResponse();
            MockFilterChain chain = new MockFilterChain();

            filter.doFilterInternal(request, response, chain);

            assertEquals(200, response.getStatus(), "La petición " + i + " debe ser permitida");
            assertNotNull(response.getHeader("X-Rate-Limit-Remaining"));
        }

        // La 6ta petición debe ser rechazada con HTTP 429
        MockHttpServletRequest request6 = new MockHttpServletRequest("POST", "/login");
        request6.setRemoteAddr(testIp);
        MockHttpServletResponse response6 = new MockHttpServletResponse();
        MockFilterChain chain6 = new MockFilterChain();

        filter.doFilterInternal(request6, response6, chain6);

        assertEquals(429, response6.getStatus(), "La 6ta petición debe ser bloqueada con HTTP 429");
        assertEquals("0", response6.getHeader("X-Rate-Limit-Remaining"));
        assertNotNull(response6.getHeader("Retry-After"), "Debe incluir cabecera Retry-After");
        assertTrue(response6.getContentAsString().contains("Demasiadas solicitudes"));
    }

    @Test
    @DisplayName("Los recursos estáticos no son afectados por el Rate Limiting")
    void testStaticResourcesBypassRateLimiting() throws ServletException, IOException {
        String testIp = "192.168.1.101";

        // Realizar 10 peticiones a un recurso estático
        for (int i = 1; i <= 10; i++) {
            MockHttpServletRequest request = new MockHttpServletRequest("GET", "/css/styles.css");
            request.setRemoteAddr(testIp);
            MockHttpServletResponse response = new MockHttpServletResponse();
            MockFilterChain chain = new MockFilterChain();

            filter.doFilterInternal(request, response, chain);

            assertEquals(200, response.getStatus(), "Los archivos CSS nunca deben ser bloqueados");
        }
    }

    @Test
    @DisplayName("Rutas pesadas de carga masiva CSV bloquean peticiones consecutivas inmediatas")
    void testHeavyCsvUploadRateLimiting() throws ServletException, IOException {
        String testIp = "192.168.1.102";

        // 1ra subida de CSV: permitida
        MockHttpServletRequest request1 = new MockHttpServletRequest("POST", "/personaAdministradora/importarDonantesCsv");
        request1.setRemoteAddr(testIp);
        MockHttpServletResponse response1 = new MockHttpServletResponse();
        MockFilterChain chain1 = new MockFilterChain();

        filter.doFilterInternal(request1, response1, chain1);
        assertEquals(200, response1.getStatus());

        // 2da subida inmediata: bloqueada con 429
        MockHttpServletRequest request2 = new MockHttpServletRequest("POST", "/personaAdministradora/importarDonantesCsv");
        request2.setRemoteAddr(testIp);
        MockHttpServletResponse response2 = new MockHttpServletResponse();
        MockFilterChain chain2 = new MockFilterChain();

        filter.doFilterInternal(request2, response2, chain2);
        assertEquals(429, response2.getStatus());
        assertNotNull(response2.getHeader("Retry-After"));
    }

    @Test
    @DisplayName("Distintas IPs tienen baldes independientes y no se bloquean entre sí")
    void testIndependentIpsDoNotBlockEachOther() throws ServletException, IOException {
        String ipA = "10.0.0.1";
        String ipB = "10.0.0.2";

        // Agotar las 5 fichas de ipA
        for (int i = 0; i < 5; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("POST", "/login");
            req.setRemoteAddr(ipA);
            filter.doFilterInternal(req, new MockHttpServletResponse(), new MockFilterChain());
        }

        // ipA ahora está bloqueada
        MockHttpServletRequest reqBlocked = new MockHttpServletRequest("POST", "/login");
        reqBlocked.setRemoteAddr(ipA);
        MockHttpServletResponse respBlocked = new MockHttpServletResponse();
        filter.doFilterInternal(reqBlocked, respBlocked, new MockFilterChain());
        assertEquals(429, respBlocked.getStatus());

        // ipB debe seguir funcionando normalmente
        MockHttpServletRequest reqB = new MockHttpServletRequest("POST", "/login");
        reqB.setRemoteAddr(ipB);
        MockHttpServletResponse respB = new MockHttpServletResponse();
        filter.doFilterInternal(reqB, respB, new MockFilterChain());
        assertEquals(200, respB.getStatus());
    }

    @Test
    @DisplayName("Navegador web enviando POST login bloqueado es redirigido a login con parámetro ratelimit")
    void testAuthRouteRateLimitingBrowserRedirect() throws ServletException, IOException {
        String testIp = "192.168.1.105";

        for (int i = 0; i < 5; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("POST", "/login");
            req.setRemoteAddr(testIp);
            filter.doFilterInternal(req, new MockHttpServletResponse(), new MockFilterChain());
        }

        MockHttpServletRequest req6 = new MockHttpServletRequest("POST", "/login");
        req6.setRemoteAddr(testIp);
        req6.addHeader("Accept", "text/html,application/xhtml+xml");
        MockHttpServletResponse resp6 = new MockHttpServletResponse();

        filter.doFilterInternal(req6, resp6, new MockFilterChain());

        assertEquals(302, resp6.getStatus());
        assertTrue(resp6.getRedirectedUrl().contains("/login?ratelimit=true&segundos="));
    }

    @Test
    @DisplayName("GET /login no consume fichas de autenticación estricta")
    void testGetLoginDoesNotConsumeAuthTokens() throws ServletException, IOException {
        String testIp = "192.168.1.106";

        // Realizar 10 GETs a /login (deben permitirse todos y no afectar las 5 fichas de POST)
        for (int i = 0; i < 10; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("GET", "/login");
            req.setRemoteAddr(testIp);
            MockHttpServletResponse resp = new MockHttpServletResponse();
            filter.doFilterInternal(req, resp, new MockFilterChain());
            assertEquals(200, resp.getStatus());
        }

        // Aún deben quedar las 5 fichas completas para POST
        for (int i = 0; i < 5; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("POST", "/login");
            req.setRemoteAddr(testIp);
            MockHttpServletResponse resp = new MockHttpServletResponse();
            filter.doFilterInternal(req, resp, new MockFilterChain());
            assertEquals(200, resp.getStatus());
        }
    }
}
