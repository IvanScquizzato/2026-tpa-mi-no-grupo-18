package ar.edu.utn.frba.dds.notificacionService.main.services;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;

public interface WhatsappService {
  void enviarWhatsapp(Notificacion notificacion, String contacto);
}
