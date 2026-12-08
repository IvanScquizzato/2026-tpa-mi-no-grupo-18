package ar.edu.utn.frba.dds.notificacion.main.modelsEntities.Notificador.adapters.impl;

import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.Notificador.adapters.AdapterEnviarMail;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion.ArchivoAdjunto;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion.Notificacion;
import jakarta.mail.internet.MimeMessage;
import java.io.File;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component
public class JavaMailSenderAdapter implements AdapterEnviarMail {

  private static final Logger log = LoggerFactory.getLogger(JavaMailSenderAdapter.class);

  @Autowired(required = false)
  private JavaMailSender mailSender;

  public JavaMailSenderAdapter() {
  }

  public JavaMailSenderAdapter(JavaMailSender mailSender) {
    this.mailSender = mailSender;
  }

  @Override
  public boolean enviar(Notificacion notificacion, String destinatario) {
    long inicioMs = System.currentTimeMillis();
    if (mailSender == null) {
      log.info("[Flujo Resiliencia] [Mail-Adapter] JavaMailSender no configurado (modo simulado). Email simulado a '{}'.", destinatario);
      return true;
    }

    try {
      MimeMessage mimeMessage = mailSender.createMimeMessage();
      // true indica que es multipart (para adjuntos)
      MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

      helper.setFrom(notificacion.getPlantillaCanal().getRemitente());
      helper.setTo(destinatario);
      helper.setSubject(notificacion.getPlantillaCanal().getAsunto());
      // true indica que el contenido es HTML
      helper.setText(notificacion.getMensaje(), true);

      // Agregamos adjuntos si existen
      if (notificacion.getPlantillaCanal().getArchivosAdjuntos() != null) {
        for (ArchivoAdjunto adjunto : notificacion.getPlantillaCanal().getArchivosAdjuntos()) {
          // Asumimos que el nombreArchivo es el path local por ahora
          File file = new File(adjunto.getNombreArchivo());
          if (file.exists()) {
            FileSystemResource res = new FileSystemResource(file);
            helper.addAttachment(file.getName(), res);
          }
        }
      }

      mailSender.send(mimeMessage);
      log.info("[Flujo Resiliencia] [Mail-Adapter] Email enviado con éxito a '{}' en {} ms.",
          destinatario, System.currentTimeMillis() - inicioMs);
      return true;
    } catch (Exception e) {
      log.warn("[Flujo Resiliencia] [Mail-Adapter] Error enviando email a '{}' ({} ms, degradación controlada): {}",
          destinatario, System.currentTimeMillis() - inicioMs, e.getMessage());
      return false;
    }
  }
}
