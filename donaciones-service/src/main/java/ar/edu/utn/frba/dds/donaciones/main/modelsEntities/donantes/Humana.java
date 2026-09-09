package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.localizacionGeograficaDeEntidades.Direccion;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.cglib.core.Local;

import java.util.Date;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.time.Period;
import java.time.LocalDate;
import java.time.Period;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor


@Embeddable
public class Humana {

  @Transient
  private Long id; //  con poner @Transient alcanza para ignorar este id y no persistirlo? porque existe este campo en 1er lugar? si ya hay un id en donante
  /**
   * No puede ser NOT NULL: Humana y Juridica son embeddables mutuamente excluyentes
   * sobre la misma tabla donantes, y un donante juridico deja este bloque entero en null.
   * Una columna NOT NULL adentro hace que Hibernate trate al embeddable como obligatorio
   * y rechace el insert del donante juridico. La obligatoriedad segun tipoPersona se
   * valida a nivel aplicacion.
   */
  @Column(name = "nombre")
  private String nombre;

  @Column(name = "apellido")
  private String apellido;

  @Column(name = "fechaDeNacimiento")
  private LocalDate fechaDeNacimiento;
  @Column(name = "genero")
  private String genero;
  @Column(name="numeroDeDocumento")
  private String numeroDeDocumento;
  @Embedded
  private Direccion direccion;
}
