package ar.edu.utn.frba.dds.notificacionService.main.services;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;

public interface EmailService {
  void enviarEmail(Notificacion notificacion, String contacto);
}
