package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.estadoDonaciones;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EstadoDeUnaDonacion {
  private TipoDeEstado tipo;
  private LocalDate fecha;
  private String descripcion;
  private String autorDelCambioDeEstado;

}
