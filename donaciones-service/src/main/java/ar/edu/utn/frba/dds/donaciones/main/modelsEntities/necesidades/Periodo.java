package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import java.time.LocalDate;
import java.time.Period;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.converters.PeriodConverter;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity @Table(name="Periodos")
public class Periodo {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  public Periodo(Period periodoDeLaNecesidad, LocalDate fechaInicio, Double cantidadDonada) {
    this.periodoDeLaNecesidad = periodoDeLaNecesidad;
    this.fechaInicio = fechaInicio;
    this.fechaFin = fechaInicio.plus(periodoDeLaNecesidad);
    this.cantidadDonada = cantidadDonada;
  }

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_necesidad")
  private Necesidad necesidad;

  @Convert( converter = PeriodConverter.class)
  @Column(name="periodo")
  private Period periodoDeLaNecesidad;

  @Column(name="fecha_inicio")
  private LocalDate fechaInicio;

  @Column(name="fecha_fin")
  private LocalDate fechaFin;

  @Column(name="cantidad_donada")
  private Double cantidadDonada;

}
