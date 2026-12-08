package ar.edu.utn.frba.dds.notificacion.main.modelsEntities.gestorNotificacion;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificador.Notificador;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.destinatario.Destinatario;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.estadosNotificacion.TipoDeEstado;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.medioDeContacto.MedioDeContacto;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion.EntregaNotificacion;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion.Notificacion;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GestorNotificaciones {

  private static final Logger log = LoggerFactory.getLogger(GestorNotificaciones.class);

  private final List<Notificador> notificadores;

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
      EntregaNotificacion entrega = notificacion.entregaPara(medio.getValor());
      if (entrega.esEnviada()) {
        log.debug("[Flujo Resiliencia] [Notificador] Contacto '{}' ya recibió notificacionId={}; se omite para no duplicar.",
            medio.getValor(), notificacion.getId());
        continue;
      }

      Notificador notificador = notificadores.stream()
          .filter(candidato -> candidato.soporta(medio.getTipoDeContacto()))
          .findFirst()
          .orElse(null);

      if (notificador == null) {
        notificacion.registrarEntrega(medio.getValor(), medio.getTipoDeContacto(), false,
            "Sin notificador para " + medio.getTipoDeContacto(), AppClock.now());
        notificacion.registrarEvento(TipoDeEstado.ERROR);
        log.warn("[Flujo Resiliencia] [Notificador] No hay notificador para {} de notificacionId={}; queda en ERROR.",
            medio.getTipoDeContacto(), notificacion.getId());
        continue;
      }

      boolean exito = notificador.enviar(notificacion, medio.getValor());
      notificacion.registrarEntrega(medio.getValor(), medio.getTipoDeContacto(), exito,
          exito ? null : "Fallo de canal " + medio.getTipoDeContacto(), AppClock.now());

      if (exito) {
        notificacion.registrarEvento(TipoDeEstado.ENVIADA);
        log.info("[Flujo Resiliencia] [Notificador] NotificacionId={} despachada (ENVIADA) via {} a '{}' ({}).",
            notificacion.getId(), medio.getTipoDeContacto(), destinatario.getNombreCompleto(), medio.getValor());
      } else {
        notificacion.registrarEvento(TipoDeEstado.ERROR);
        log.warn("[Flujo Resiliencia] [Notificador] Falló despacho de notificacionId={} via {} a '{}' ({}); registrada en estado ERROR.",
            notificacion.getId(), medio.getTipoDeContacto(), destinatario.getNombreCompleto(), medio.getValor());
      }
    }
  }
}
