package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.Notificador.adapters;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;

public interface AdapterEnviarWhatsapp {
  boolean enviar(Notificacion notificacion, String destinatario);
}
