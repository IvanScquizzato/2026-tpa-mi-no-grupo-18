package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.Notificador;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.TipoDeContacto;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;

public class WhatsappCanal implements Notificador {
  @Override
  public boolean soporta(TipoDeContacto tipoContacto) {
    return TipoDeContacto.WHATSAPP.equals(tipoContacto);
  }

  @Override
  public boolean enviar(Notificacion notificacion, String contacto) {
    System.out.println("Enviando WHATSAPP a " + contacto + ": " + notificacion.getMensaje());
    return true;
  }
}
