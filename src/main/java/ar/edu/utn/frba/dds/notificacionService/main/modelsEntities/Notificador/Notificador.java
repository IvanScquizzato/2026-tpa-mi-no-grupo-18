package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.Notificador;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.TipoDeContacto;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;

public interface Notificador {
  boolean soporta(TipoDeContacto tipoContacto);
  boolean enviar(Notificacion notificacion, String contacto);
}
