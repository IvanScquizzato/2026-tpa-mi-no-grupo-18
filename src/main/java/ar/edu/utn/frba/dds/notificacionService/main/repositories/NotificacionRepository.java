package ar.edu.utn.frba.dds.notificacionService.main.repositories;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;

public interface NotificacionRepository {
  public void guardar(Notificacion notificacion);
}
