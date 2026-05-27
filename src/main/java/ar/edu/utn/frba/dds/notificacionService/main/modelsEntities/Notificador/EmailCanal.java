package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.Notificador;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.TipoDeContacto;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

public class EmailCanal implements Notificador {

  private JavaMailSender mailSender;

  public EmailCanal() {
  }

  public EmailCanal(JavaMailSender mailSender) {
    this.mailSender = mailSender;
  }

  @Override
  public boolean soporta(TipoDeContacto tipoContacto) {
    return TipoDeContacto.EMAIL.equals(tipoContacto);
  }

  @Override
  public boolean enviar(Notificacion notificacion, String contacto) {
    try {
      SimpleMailMessage message = new SimpleMailMessage();
      message.setFrom(notificacion.getPlantillaCanal().getRemitente());
      message.setTo(contacto);
      message.setSubject(notificacion.getPlantillaCanal().getAsunto());
      message.setText(notificacion.getMensaje());

      if (mailSender != null) {
        mailSender.send(message);
        System.out.println("EMAIL enviado con éxito a " + contacto);
      } else {
        System.out.println("[MOCK] Enviando EMAIL (JavaMailSender no configurado) a " + contacto + ": " + notificacion.getMensaje());
      }
      return true;
    } catch (Exception e) {
      System.err.println("Error enviando EMAIL a " + contacto + ": " + e.getMessage());
      return false;
    }
  }
}
