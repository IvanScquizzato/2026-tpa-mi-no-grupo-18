package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.localizacionGeograficaDeEntidades.Direccion;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.Transient;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class Humana {

  @Transient
  private Long id; //  con poner @Transient alcanza para ignorar este id y no persistirlo? porque existe este campo en 1er lugar? si ya hay un id en donante

  @Column(name = "nombre")
  private String nombre;

  @Column(name = "apellido")
  private String apellido;

  @Column(name = "fechaDeNacimiento")
  private LocalDate fechaDeNacimiento;

  @Column(name = "genero")
  private String genero;

  @Column(name = "numeroDeDocumento")
  private String numeroDeDocumento;

  @Embedded private Direccion direccion;
}
