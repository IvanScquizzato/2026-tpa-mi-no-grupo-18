package ar.edu.utn.frba.dds.incentivosService;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.difusion.MensajeDifusion;
import ar.edu.utn.frba.dds.incentivosService.main.services.DifusionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@ExtendWith(MockitoExtension.class)
public class DifusionServiceTest {

  private MockRestServiceServer mockServer;

  // Inyectamos el servicio que vamos a probar.
  @InjectMocks
  private DifusionService difusionService;

  @BeforeEach
  void setUp() {
    // HTTP Client de Spring para hacer las llamadas a n8n
    RestTemplate restTemplate = new RestTemplate();

    // Mock del servidor para interpretar las llamadas del RestTemplate
    mockServer = MockRestServiceServer.createServer(restTemplate);

    // Inyectamos el RestTemplate y la URL de n8n en el servicio para que use el
    // mock.
    ReflectionTestUtils.setField(difusionService, "restTemplate", restTemplate);
    ReflectionTestUtils.setField(difusionService, "urlN8n", "http://url-falsa.com");
  }

  @Test
  void siElMensajeSeEnviaCorrectamenteCambiaDeEstado() {
    MensajeDifusion mensaje = new MensajeDifusion("Juan", "Oro", "Mision 1");

    mockServer.expect(requestTo("http://url-falsa.com"))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withSuccess("OK", MediaType.TEXT_PLAIN));

    difusionService.difundirMensajeObtencionInsignia(mensaje);

    assertEquals(MensajeDifusion.EstadoMensaje.ENVIADO, mensaje.getEstado());
    assertEquals(0, mensaje.getCantidadDeIntentos());

    mockServer.verify();
  }

  @Test
  void siFallaElEnvioSumaUnReintento() {
    MensajeDifusion mensaje = new MensajeDifusion("Juan", "Oro", "Mision 1");

    mockServer.expect(requestTo("http://url-falsa.com"))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

    difusionService.difundirMensajeObtencionInsignia(mensaje);

    assertEquals(MensajeDifusion.EstadoMensaje.PENDIENTE, mensaje.getEstado());
    assertEquals(1, mensaje.getCantidadDeIntentos());

    mockServer.verify();
  }
}