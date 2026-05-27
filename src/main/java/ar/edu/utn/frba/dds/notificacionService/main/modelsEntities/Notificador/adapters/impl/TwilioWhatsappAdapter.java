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
    // Leemos del Environment (que ahora incluye el .env.twilio.local)
    String accountSid = env.getProperty("TWILIO_ACCOUNT_SID");
    String authToken = env.getProperty("TWILIO_AUTH_TOKEN");
    
    // IMPORTANTE: Para WhatsApp Sandbox el número es específico (+14155238886)
    // Lo ideal es tenerlo en el .env, pero si no está, usamos el default de sandbox.
    String fromNumber = env.getProperty("TWILIO_WHATSAPP_FROM", "+14155238886");

    try {
      if (accountSid == null || authToken == null) {
        System.out.println("[MOCK] WhatsApp simulado (faltan credenciales): " + destinatario);
        return true;
      }

      Twilio.init(accountSid, authToken);
      
      // Limpiamos y formateamos el destinatario
      String cleanDest = destinatario.trim();
      if (!cleanDest.startsWith("whatsapp:")) {
          cleanDest = "whatsapp:" + (cleanDest.startsWith("+") ? "" : "+") + cleanDest;
      }

      // Limpiamos y formateamos el remitente
      String cleanFrom = fromNumber.trim();
      if (!cleanFrom.startsWith("whatsapp:")) {
          cleanFrom = "whatsapp:" + (cleanFrom.startsWith("+") ? "" : "+") + cleanFrom;
      }

      Message message = Message.creator(
          new PhoneNumber(cleanDest),
          new PhoneNumber(cleanFrom),
          notificacion.getMensaje()
      ).create();

      System.out.println("WhatsApp enviado con éxito. SID: " + message.getSid());
      return true;
    } catch (Exception e) {
      System.err.println("Error enviando WhatsApp: " + e.getMessage());
      return false;
    }
  }
}
