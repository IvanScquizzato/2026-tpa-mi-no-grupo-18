package ar.edu.utn.frba.dds.incentivos;

import ar.edu.utn.frba.dds.incentivos.main.dtos.InsigniaObtenidaRequest;
import ar.edu.utn.frba.dds.incentivos.main.infrastructure.difusionInsignias.DifusionAdapter;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.difusion.MensajeDifusion;
import ar.edu.utn.frba.dds.incentivos.main.repositories.MensajeDifusionRepository;
import ar.edu.utn.frba.dds.incentivos.main.services.impl.DifusionServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class DifusionServiceTest {

  @Mock
  private MensajeDifusionRepository mockRepository;

  // 1. Mockeamos la interfaz del Adapter.
  // No nos importa si por detrás usa HTTP, Kafka o señales de humo.
  @Mock
  private DifusionAdapter mockAdapter;

  @InjectMocks
  private DifusionServiceImpl difusionService;

  // Eliminamos el @BeforeEach con el MockRestServiceServer porque ya no aplica aquí.

  @Test
  void siElMensajeSeEnviaCorrectamenteCambiaDeEstado() {
    // GIVEN
    InsigniaObtenidaRequest request = new InsigniaObtenidaRequest("Juan", "Oro", "Mision 1");
    // No necesitamos configurar el mockAdapter para el caso de éxito,
    // porque por defecto los mocks no hacen nada (simulan un envío exitoso que no lanza excepción).

    // WHEN
    difusionService.difundirMensajeObtencionInsignia(request);

    // THEN
    ArgumentCaptor<MensajeDifusion> mensajeCaptor = ArgumentCaptor.forClass(MensajeDifusion.class);
    verify(mockRepository).guardarMensaje(mensajeCaptor.capture());

    MensajeDifusion mensaje = mensajeCaptor.getValue();
    assertEquals(MensajeDifusion.EstadoMensaje.ENVIADO, mensaje.getEstado());
    assertEquals(0, mensaje.getCantidadDeIntentos());
  }

  @Test
  void siFallaElEnvioSumaUnReintento() throws Exception{
    // GIVEN
    InsigniaObtenidaRequest request = new InsigniaObtenidaRequest("Juan", "Oro", "Mision 1");

    // 2. Simulamos que el adapter arroja una excepción cuando intenta difundir
    doThrow(new RuntimeException("Error simulado de conexión"))
        .when(mockAdapter).difundir(any(MensajeDifusion.class));

    // WHEN
    difusionService.difundirMensajeObtencionInsignia(request);

    // THEN
    ArgumentCaptor<MensajeDifusion> mensajeCaptor = ArgumentCaptor.forClass(MensajeDifusion.class);
    verify(mockRepository).guardarMensaje(mensajeCaptor.capture());

    MensajeDifusion mensaje = mensajeCaptor.getValue();
    assertEquals(MensajeDifusion.EstadoMensaje.PENDIENTE, mensaje.getEstado());
    assertEquals(1, mensaje.getCantidadDeIntentos());
  }
}