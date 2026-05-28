package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.gestorNotificacion;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.Notificador.Notificador;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.destinatario.Destinatario;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.estadosNotificacion.TipoDeEstado;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.MedioDeContacto;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GestorNotificaciones {

  @Autowired
  private List<Notificador> notificadores;

  public GestorNotificaciones() {
  }

  public GestorNotificaciones(List<Notificador> notificadores) {
    this.notificadores = notificadores;
  }

  public void despachadorDeNotificaciones(Notificacion notificacion, String mensaje) {
    Destinatario destinatario = notificacion.getDestinatario();
    List<MedioDeContacto> contactosPreferidos = destinatario.obtenerContactosPreferidos();

    for (MedioDeContacto medio : contactosPreferidos) {
      notificadores.stream()
          .filter(notificador -> notificador.soporta(medio.getTipoDeContacto()))
          .findFirst()
          .ifPresent(notificador -> {
            boolean exito = notificador.enviar(notificacion, medio.getValor());
            if (exito) {
              notificacion.registrarEvento(TipoDeEstado.ENVIADA);
            } else {
              notificacion.registrarEvento(TipoDeEstado.ERROR);
            }
          });
    }
  }
}
