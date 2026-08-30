package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades;

import java.time.LocalDate;
import java.time.Period;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Periodo {
  private Long id;
  private Period periodoDeLaNecesidad;
  private LocalDate fechaInicio;
  private LocalDate fechaFin;
  private Double cantidadDonada;

  public Periodo(Long id, Period periodoDeLaNecesidad, LocalDate fechaInicio, Double cantidadDonada) {
    this.id = id;
    this.periodoDeLaNecesidad = periodoDeLaNecesidad;
    this.fechaInicio = fechaInicio;
    this.fechaFin = fechaInicio.plus(periodoDeLaNecesidad);
    this.cantidadDonada = cantidadDonada;
  }
}
