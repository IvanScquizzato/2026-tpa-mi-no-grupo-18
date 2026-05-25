package ar.edu.utn.frba.dds.incentivosService;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.difusion.MensajeDifusion;
import ar.edu.utn.frba.dds.incentivosService.main.repositories.MensajeDifusionRepository;
import ar.edu.utn.frba.dds.incentivosService.main.services.impl.DifusionWorker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DifusionWorkerTest {

  @Mock // Libreta falsa
  private MensajeDifusionRepository repository;

  @Mock // Herramienta HTTP falsa
  private RestTemplate restTemplate;

  @InjectMocks // Nuestro worker real, pero armado con las piezas falsas de arriba
  private DifusionWorker worker;

  @BeforeEach
  void setUp() {
    // Le inyectamos manualmente la URL falsa para el test usando una utilidad de
    // Spring
    ReflectionTestUtils.setField(worker, "urlN8n", "http://url-falsa.com");
  }

  @Test
  void siElMensajeSeEnviaCorrectamenteCambiaDeEstado() {
    // 1. PREPARACIÓN (Arrange)
    MensajeDifusion mensaje = new MensajeDifusion("Juan", "Oro", "Mision 1");

    // Le decimos a la libreta falsa: "Cuando el worker te pida pendientes,
    // devolvele esta lista"
    when(repository.obtenerMensajesPendientes()).thenReturn(List.of(mensaje));

    // Le decimos al RestTemplate falso: "Cuando intenten hacer POST, devolvé un
    // String cualquiera (simulando éxito)"
    when(restTemplate.postForObject(eq("http://url-falsa.com"), any(), eq(String.class)))
        .thenReturn("OK");

    // 2. EJECUCIÓN (Act)
    worker.procesarMensajesPendientes();

    // 3. VERIFICACIÓN (Assert)
    // Verificamos que el estado ahora sea ENVIADO
    assertEquals(MensajeDifusion.EstadoMensaje.ENVIADO, mensaje.getEstado());
    // Verificamos que los intentos sigan en 0
    assertEquals(0, mensaje.getCantidadDeIntentos());
    // Verificamos que efectivamente se haya llamado al RestTemplate
    verify(restTemplate, times(1)).postForObject(eq("http://url-falsa.com"), any(), eq(String.class));
  }

  @Test
  void siFallaElEnvioSumaUnReintento() {
    MensajeDifusion mensaje = new MensajeDifusion("Juan", "Oro", "Mision 1");
    when(repository.obtenerMensajesPendientes()).thenReturn(List.of(mensaje));

    // Simulamos que el POST tira un error (se cae internet, n8n apagado, etc.)
    when(restTemplate.postForObject(anyString(), any(), any()))
        .thenThrow(new RuntimeException("Error de conexión"));

    worker.procesarMensajesPendientes();

    // El estado debe seguir pendiente
    assertEquals(MensajeDifusion.EstadoMensaje.PENDIENTE, mensaje.getEstado());
    // Se le tuvo que sumar un reintento
    assertEquals(1, mensaje.getCantidadDeIntentos());
  }
}