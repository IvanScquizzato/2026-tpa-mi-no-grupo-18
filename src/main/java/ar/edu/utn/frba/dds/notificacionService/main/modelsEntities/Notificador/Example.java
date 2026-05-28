package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.Notificador;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

public class Example {

  public static final String ACCOUNT_SID = "***REMOVED***";
  public static final String AUTH_TOKEN = "***REMOVED***";

  public static void main(String[] args) {

    Twilio.init(ACCOUNT_SID, AUTH_TOKEN);

    Message message = Message.creator(
        new PhoneNumber("whatsapp:+5491139393202"),
        new PhoneNumber("whatsapp:+14155238886"),
        "Hola desde Twiliod!"
    ).create();

    System.out.println(message.getSid());
  }
}