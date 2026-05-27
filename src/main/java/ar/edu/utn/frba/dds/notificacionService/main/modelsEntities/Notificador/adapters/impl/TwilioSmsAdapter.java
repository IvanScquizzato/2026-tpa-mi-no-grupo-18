package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.Notificador.adapters.impl;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.Notificador.adapters.AdapterEnviarSms;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class TwilioSmsAdapter implements AdapterEnviarSms {

  @Override
  public boolean enviar(Notificacion notificacion, String destinatario) {
    // Hardcoded como pediste para tus pruebas
    String accountSid = "***REMOVED***";
    String authToken = "***REMOVED***";
    String fromNumber = "+12183062794";

    try {
      Twilio.init(accountSid, authToken);

      // Limpiamos y formateamos el destinatario
      String cleanDest = destinatario.trim();

      // FIX para Argentina: Para SMS (no WhatsApp), Twilio a veces falla con el '9'.
      // Si empieza con +549 o 549, le sacamos el 9.
      if (cleanDest.startsWith("+549")) {
          cleanDest = "+54" + cleanDest.substring(4);
      } else if (cleanDest.startsWith("549")) {
          cleanDest = "+54" + cleanDest.substring(3);
      } else if (!cleanDest.startsWith("+")) {
          cleanDest = "+" + cleanDest;
      }

      Message message = Message.creator(
          new PhoneNumber(cleanDest),
          new PhoneNumber(fromNumber),
          notificacion.getMensaje()
      ).create();

      System.out.println("SMS enviado con éxito. SID: " + message.getSid());
      return true;
    } catch (Exception e) {
      System.err.println("Error enviando SMS a " + destinatario + ": " + e.getMessage());
      return false;
    }
  }
}
