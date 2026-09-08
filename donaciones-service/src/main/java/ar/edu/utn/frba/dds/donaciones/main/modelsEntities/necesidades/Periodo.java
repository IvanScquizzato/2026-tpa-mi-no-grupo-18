package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades;

import java.time.LocalDate;
import java.time.Period;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity @Table(name="Periodos")
public class Periodo {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  public Periodo(Long id, Period periodoDeLaNecesidad, LocalDate fechaInicio, Double cantidadDonada) {
    this.id = id;
    this.periodoDeLaNecesidad = periodoDeLaNecesidad;
    this.fechaInicio = fechaInicio;
    this.fechaFin = fechaInicio.plus(periodoDeLaNecesidad);
    this.cantidadDonada = cantidadDonada;
  }

  public Periodo(Period periodoDeLaNecesidad, LocalDate fechaInicio, Double cantidadDonada) {
    this.periodoDeLaNecesidad = periodoDeLaNecesidad;
    this.fechaInicio = fechaInicio;
    this.fechaFin = fechaInicio.plus(periodoDeLaNecesidad);
    this.cantidadDonada = cantidadDonada;
  }

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_necesidad")
  private Necesidad necesidad;

  @Column(name="periodo")
  private Period periodoDeLaNecesidad;

  @Column(name="fecha_inicio")
  private LocalDate fechaInicio;

  @Column(name="fecha_fin")
  private LocalDate fechaFin;

  @Column(name="cantidad_donada")
  private Double cantidadDonada;
}
