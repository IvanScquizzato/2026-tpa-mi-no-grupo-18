package ar.edu.utn.frba.dds.notificacion.main.modelsEntities.Notificador.adapters.impl;

import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.Notificador.adapters.AdapterEnviarSms;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion.Notificacion;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.rest.api.v2010.account.MessageCreator;
import com.twilio.type.PhoneNumber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class TwilioSmsAdapter implements AdapterEnviarSms {
  private static final Logger log = LoggerFactory.getLogger(TwilioSmsAdapter.class);

  @Autowired
  private Environment env;

  @Override
  public boolean enviar(Notificacion notificacion, String destinatario) {
    long inicioMs = System.currentTimeMillis();
    String accountSid = env.getProperty("TWILIO_ACCOUNT_SID");
    String authToken = env.getProperty("TWILIO_AUTH_TOKEN");
    String fromNumber = env.getProperty("TWILIO_SMS_FROM");

    log.debug("[Flujo Resiliencia] [SMS-Adapter] Intentando enviar SMS via Twilio a '{}' (from='{}', credencialesConfiguradas={}).",
        destinatario, fromNumber != null ? fromNumber : "MISSING", accountSid != null && authToken != null);

    try {
      if (accountSid == null || authToken == null || fromNumber == null) {
        log.info("[Flujo Resiliencia] [SMS-Adapter] SMS simulado (credenciales Twilio no configuradas) para '{}'.", destinatario);
        return true;
      }
      Twilio.init(accountSid, authToken);

      String cleanDest = destinatario.trim().replaceAll("\\s+", "").replaceAll("-", "");

      if (!cleanDest.startsWith("+")) {
        cleanDest = "+" + cleanDest;
      }

      // Si es +549XXXXXXXXXX (13 dígitos), le sacamos el 9 para que quede +54XXXXXXXXXX (12 dígitos)
      if (cleanDest.startsWith("+549") && cleanDest.length() == 14) {
        cleanDest = "+54" + cleanDest.substring(4);
        log.debug("[SMS-Adapter] Aplicado formato Argentina al destinatario: '{}'.", cleanDest);
      }

      log.debug("[SMS-Adapter] Enviando SMS a '{}' desde '{}'.", cleanDest, fromNumber);

      Message message = null;

      // Verificamos si la notificación tiene una plantilla con SID de Twilio para usar la Content API
      if (notificacion.getPlantillaCanal() != null && notificacion.getPlantillaCanal().getNombrePlantilla() != null) {
        String contentSid = null;
        String nombreSid = notificacion.getPlantillaCanal().getNombrePlantilla();
        String variablesJson = notificacion.getPlantillaCanal().getVariablesAsJson();

        if ("DONACION_ASIGNADA_ENTIDAD".equals(nombreSid)) {
          contentSid = env.getProperty("TWILIO_DONACION_ASIGNADA_ENTIDAD");
        } else if ("DONACION_ASIGNADA_DONANTE".equals(nombreSid)) {
          contentSid = env.getProperty("TWILIO_DONACION_ASIGNADA_DONANTE");
        }

        if (contentSid != null && !contentSid.isBlank()) {
          log.debug("[SMS-Adapter] Usando Content API de Twilio (templateSid={}).", contentSid);
          try {
            message = Message.creator(new PhoneNumber(cleanDest), new PhoneNumber(fromNumber), "")
                .setContentSid(contentSid.trim())
                .setContentVariables(variablesJson)
                .create();
          } catch (Exception templateEx) {
            log.warn("[SMS-Adapter] Falló envío con Content SID '{}' ({}); reintentando con mensaje de texto default.",
                contentSid, templateEx.getMessage());
          }
        } else {
          log.debug("[SMS-Adapter] Sin Content SID configurado para '{}'; usando mensaje de texto default.", nombreSid);
        }
      }

      if (message == null) {
        log.debug("[SMS-Adapter] Usando SMS tradicional de texto plano.");
        MessageCreator creator = Message.creator(
            new PhoneNumber(cleanDest),
            new PhoneNumber(fromNumber),
            notificacion.getMensaje()
        );
        message = creator.create();
      }

      log.info("[Flujo Resiliencia] [SMS-Adapter] SMS enviado con éxito a '{}' (SID={}, tiempo={} ms).",
          cleanDest, message.getSid(), System.currentTimeMillis() - inicioMs);
      return true;
    } catch (Exception e) {
      log.warn("[Flujo Resiliencia] [SMS-Adapter] Error enviando SMS a '{}' ({} ms, degradación controlada): {}",
          destinatario, System.currentTimeMillis() - inicioMs, e.getMessage());
      return false;
    }
  }
}
