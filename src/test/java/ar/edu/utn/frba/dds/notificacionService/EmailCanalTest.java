/*package ar.edu.utn.frba.dds.notificacionService;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.Notificador.canales.EmailCanal;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.destinatario.Destinatario;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.MedioDeContacto;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.TipoDeContacto;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.PlantillaCanal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class EmailCanalTest {

  private JavaMailSender mailSenderMock;
  private EmailCanal emailCanal;
  private Notificacion notificacion;

  @BeforeEach
  public void setUp() {
    mailSenderMock = Mockito.mock(JavaMailSender.class);
    emailCanal = new EmailCanal(mailSenderMock);

    MedioDeContacto medio = new MedioDeContacto("test@example.com", TipoDeContacto.EMAIL, true);
    Destinatario destinatario = new Destinatario("Test User", Collections.singletonList(medio));
    
    PlantillaCanal plantilla = new PlantillaCanal(
        "Asunto Test",
        "Cuerpo Test",
        "sender@donatrack.com",
        null, null, null, null,
        LocalDateTime.now(),
        TipoDeContacto.EMAIL
    );

    notificacion = new Notificacion(
        destinatario,
        "Mensaje de prueba",
        plantilla,
        new ArrayList<>()
    );
  }

  @Test
  public void testEnviarEmailLlamaAlMailSender() {
    // Act
    emailCanal.enviar(notificacion, "test@example.com");

    // Assert
    // Verificamos que se haya llamado al método send del mailSenderMock exactamente 1 vez
    verify(mailSenderMock, times(1)).send(any(SimpleMailMessage.class));
  }
}
*/