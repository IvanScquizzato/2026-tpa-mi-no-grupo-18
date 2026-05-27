package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.Notificador;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.TipoDeContacto;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

public class WhatsappCanal implements Notificador {

  private String accountSid;
  private String authToken;
  private String fromPhoneNumber;

  public WhatsappCanal() {
    this.accountSid = System.getenv("TWILIO_ACCOUNT_SID");
    this.authToken = System.getenv("TWILIO_AUTH_TOKEN");
    this.fromPhoneNumber = System.getenv("TWILIO_FROM_NUMBER");
  }

  public WhatsappCanal(String accountSid, String authToken, String fromPhoneNumber) {
    this.accountSid = accountSid;
    this.authToken = authToken;
    this.fromPhoneNumber = fromPhoneNumber;
  }

  @Override
  public boolean soporta(TipoDeContacto tipoContacto) {
    return TipoDeContacto.WHATSAPP.equals(tipoContacto);
  }

  @Override
  public boolean enviar(Notificacion notificacion, String contacto) {
    try {
      if (accountSid == null || authToken == null || fromPhoneNumber == null) {
        System.err.println("Twilio credentials not configured. WhatsApp message not sent.");
        return false;
      }

      Twilio.init(accountSid, authToken);

      Message message = Message.creator(
          new PhoneNumber("whatsapp:" + contacto),
          new PhoneNumber("whatsapp:" + fromPhoneNumber),
          notificacion.getMensaje()
      ).create();

      System.out.println("WHATSAPP enviado con éxito. SID: " + message.getSid());
      return true;
    } catch (Exception e) {
      System.err.println("Error enviando WHATSAPP a " + contacto + ": " + e.getMessage());
      return false;
    }
  }
}
