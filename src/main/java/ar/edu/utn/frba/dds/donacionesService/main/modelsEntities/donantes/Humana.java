package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.localizacionGeograficaDeEntidades.Direccion;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.time.Period;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Humana {
  private String nombre;
  private String apellido;
  private LocalDate fechaDeNacimiento;
  private String genero;
  private String numeroDeDocumento;
  private Direccion direccion;

  public Integer getEdad(){
    return Period.between(LocalDate.now(),fechaDeNacimiento).getYears();
  }

}
