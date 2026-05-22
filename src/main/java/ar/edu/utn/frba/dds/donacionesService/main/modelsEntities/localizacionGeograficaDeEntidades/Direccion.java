package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.localizacionGeograficaDeEntidades;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Direccion {

  private String calle;
  private Integer altura;
  private Ciudad ciudad;
  private Double latitud;
  private Double longitud;


}
