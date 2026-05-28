package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.estadosNotificacion;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoNotificacion {
  private LocalDateTime fechaHora;
  private TipoDeEstado tipo;
}
