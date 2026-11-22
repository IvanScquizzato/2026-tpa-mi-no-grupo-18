package ar.edu.utn.frba.dds.notificacion.main.modelsEntities.gestorNotificacion;

import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.Notificador.Notificador;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.destinatario.Destinatario;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.estadosNotificacion.TipoDeEstado;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.medioDeContacto.MedioDeContacto;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion.Notificacion;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GestorNotificaciones {

  private static final Logger log = LoggerFactory.getLogger(GestorNotificaciones.class);

  private List<Notificador> notificadores;

  public GestorNotificaciones(List<Notificador> notificadores) {
    this.notificadores = notificadores;
  }

  public void despachadorDeNotificaciones(Notificacion notificacion, String mensaje) {
    Destinatario destinatario = notificacion.getDestinatario();
    List<MedioDeContacto> contactosPreferidos = destinatario.obtenerContactosPreferidos();

    if (contactosPreferidos.isEmpty()) {
      log.warn("[Flujo Resiliencia] [Notificador] Destinatario '{}' no posee contactos preferidos para despachar notificacionId={}.",
          destinatario.getNombreCompleto(), notificacion.getId());
    }

    for (MedioDeContacto medio : contactosPreferidos) {
      notificadores.stream()
          .filter(notificador -> notificador.soporta(medio.getTipoDeContacto()))
          .findFirst()
          .ifPresent(notificador -> {
            boolean exito = notificador.enviar(notificacion, medio.getValor());
            if (exito) {
              notificacion.registrarEvento(TipoDeEstado.ENVIADA);
              log.info("[Flujo Resiliencia] [Notificador] NotificacionId={} despachada (ENVIADA) via {} a '{}' ({}).",
                  notificacion.getId(), medio.getTipoDeContacto(), destinatario.getNombreCompleto(), medio.getValor());
            } else {
              notificacion.registrarEvento(TipoDeEstado.ERROR);
              log.warn("[Flujo Resiliencia] [Notificador] Falló despacho de notificacionId={} via {} a '{}' ({}); registrada en estado ERROR.",
                  notificacion.getId(), medio.getTipoDeContacto(), destinatario.getNombreCompleto(), medio.getValor());
            }
          });
    }
  }
}
