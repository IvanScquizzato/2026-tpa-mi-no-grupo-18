package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.destinatario.Destinatario;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.estadosNotificacion.EstadoNotificacion;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.estadosNotificacion.TipoDeEstado;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.TipoDeContacto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notificacion {
  private Destinatario destinatario;
  private String mensaje;
  private PlantillaCanal plantillaCanal;
  private List<EstadoNotificacion> estadoNotificaciones = new ArrayList<>();
  private Long id;

  public void registrarEvento(TipoDeEstado tipoEstado) {
    this.estadoNotificaciones.add(new EstadoNotificacion(LocalDateTime.now(), tipoEstado));
  }

  public EstadoNotificacion obtenerUltimoEstado() {
    if (estadoNotificaciones.isEmpty()) return null;
    return estadoNotificaciones.get(estadoNotificaciones.size() - 1);
  }
}
