package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.notificaciones;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Setter
@Getter
public class Notificacion {
  private Integer idUsuario;
  private String motivo;
  private String mensaje;
  private LocalDate fechaEmision;
  private boolean leida;
}
