package ar.edu.utn.frba.dds.notificacion.main.modelsEntities.Notificador.adapters.impl;

import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.Notificador.adapters.AdapterEnviarWhatsapp;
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
public class TwilioWhatsappAdapter implements AdapterEnviarWhatsapp {

  private static final Logger log = LoggerFactory.getLogger(TwilioWhatsappAdapter.class);

  @Autowired
  private Environment env;

  @Override
  public boolean enviar(Notificacion notificacion, String destinatario) {
    long inicioMs = System.currentTimeMillis();
    String accountSid = env.getProperty("TWILIO_ACCOUNT_SID");
    String authToken = env.getProperty("TWILIO_AUTH_TOKEN");
    String fromNumber = env.getProperty("TWILIO_WHATSAPP_FROM");

    log.debug("[Flujo Resiliencia] [WhatsApp-Adapter] Intentando enviar WhatsApp via Twilio a '{}' (from='{}', credencialesConfiguradas={}).",
        destinatario, fromNumber != null ? fromNumber : "MISSING", accountSid != null && authToken != null);

    try {
      if (accountSid == null || authToken == null || fromNumber == null) {
        log.info("[Flujo Resiliencia] [WhatsApp-Adapter] WhatsApp simulado (credenciales Twilio no configuradas) para '{}'.", destinatario);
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

      log.debug("[WhatsApp-Adapter] Enviando WhatsApp a '{}' desde '{}'.", cleanDest, cleanFrom);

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
          log.debug("[WhatsApp-Adapter] Usando Content API de Twilio (templateSid={}).", contentSid);
          try {
            message = Message.creator(
                    new PhoneNumber(cleanDest),
                    new PhoneNumber(cleanFrom),
                    ""
                )
                .setContentSid(contentSid.trim())
                .setContentVariables(variablesJson)
                .create();
          } catch (Exception templateEx) {
            log.warn("[WhatsApp-Adapter] Falló envío con Content SID '{}' ({}); reintentando con mensaje de texto default.",
                contentSid, templateEx.getMessage());
          }
        } else {
          log.debug("[WhatsApp-Adapter] Sin Content SID configurado para '{}'; usando mensaje de texto default.", nombreSid);
        }
      }

      if (message == null) {
        log.debug("[WhatsApp-Adapter] Usando WhatsApp tradicional de texto plano.");
        MessageCreator creator = Message.creator(
            new PhoneNumber(cleanDest),
            new PhoneNumber(cleanFrom),
            notificacion.getMensaje()
        );
        message = creator.create();
      }
      log.info("[Flujo Resiliencia] [WhatsApp-Adapter] WhatsApp enviado con éxito a '{}' (SID={}, tiempo={} ms).",
          cleanDest, message.getSid(), System.currentTimeMillis() - inicioMs);
      return true;

    } catch (Exception e) {
      log.warn("[Flujo Resiliencia] [WhatsApp-Adapter] Error enviando WhatsApp a '{}' ({} ms, degradación controlada): {}",
          destinatario, System.currentTimeMillis() - inicioMs, e.getMessage());
      return false;
    }
  }
}