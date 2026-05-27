package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.Notificador.adapters.impl;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.Notificador.adapters.AdapterEnviarWhatsapp;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class TwilioWhatsappAdapter implements AdapterEnviarWhatsapp {

  @Autowired
  private Environment env;

  @Override
  public boolean enviar(Notificacion notificacion, String destinatario) {
    String accountSid = env.getProperty("TWILIO_ACCOUNT_SID");
    String authToken = env.getProperty("TWILIO_AUTH_TOKEN");
    String fromNumber = env.getProperty("TWILIO_WHATSAPP_FROM");

    System.out.println("[DEBUG] Intentando enviar WhatsApp con Twilio...");
    System.out.println("[DEBUG] Account SID: " + (accountSid != null ? accountSid.substring(0, 5) + "..." : "MISSING"));
    System.out.println("[DEBUG] From Number: " + (fromNumber != null ? fromNumber : "MISSING"));

    try {
      if (accountSid == null || authToken == null || fromNumber == null) {
        System.out.println("[MOCK] WhatsApp simulado (faltan credenciales o remitente): " + destinatario);
        return true;
      }

      Twilio.init(accountSid, authToken);
      
      // Limpiamos y formateamos el destinatario
      String cleanDest = destinatario.trim().replaceAll("\\s+", "").replaceAll("-", "");
      if (!cleanDest.startsWith("whatsapp:")) {
          cleanDest = "whatsapp:" + (cleanDest.startsWith("+") ? "" : "+") + cleanDest;
      }

      // Limpiamos y formateamos el remitente
      String cleanFrom = fromNumber.trim().replaceAll("\\s+", "").replaceAll("-", "");
      if (!cleanFrom.startsWith("whatsapp:")) {
          cleanFrom = "whatsapp:" + (cleanFrom.startsWith("+") ? "" : "+") + cleanFrom;
      }

      System.out.println("[DEBUG] Enviando WhatsApp a: " + cleanDest + " desde: " + cleanFrom);

      Message message = Message.creator(
          new PhoneNumber(cleanDest),
          new PhoneNumber(cleanFrom),
          notificacion.getMensaje()
      ).create();

      System.out.println("WhatsApp enviado con éxito. SID: " + message.getSid());
      return true;
    } catch (Exception e) {
      System.err.println("Error enviando WhatsApp a " + destinatario + ": " + e.getMessage());
      e.printStackTrace();
      return false;
    }
  }
}
