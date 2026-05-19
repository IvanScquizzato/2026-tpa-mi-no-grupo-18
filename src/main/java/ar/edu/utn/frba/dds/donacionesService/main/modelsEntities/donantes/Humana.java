package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.localizacionGeograficaDeEntidades.Direccion;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Humana {
  private String nombre;
  private String apellido;
  private Date fechaDeNacimiento;
  private String genero;
  private String numeroDeDocumento;
  private Direccion direccion;
}
