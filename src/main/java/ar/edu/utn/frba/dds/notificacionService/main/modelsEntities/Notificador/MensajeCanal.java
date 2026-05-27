package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.Notificador;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.TipoDeContacto;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;

public class MensajeCanal implements Notificador {
  @Override
  public boolean soporta(TipoDeContacto tipoContacto) {
    return TipoDeContacto.SMS.equals(tipoContacto);
  }

  @Override
  public boolean enviar(Notificacion notificacion, String contacto) {
    System.out.println("Enviando SMS a " + contacto + ": " + notificacion.getMensaje());

    return true;
  }
}
