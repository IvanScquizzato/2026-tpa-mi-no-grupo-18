package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.categorias.Subcategoria;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Bien {
  private String nombre;
  private String descripcion;
  private Foto foto;
  private Integer cantidad;
  private Subcategoria subcategoria;
  private String unidadDeMedida;
  private LocalDate fechaVencimiento;
  private EstadoDeBienNoPerecedero estado;


  public Boolean noEstaVencido(){

    if(this.fechaVencimiento == null){
      return true;
    }

    return this.fechaVencimiento.isAfter(LocalDate.now());
  }
}
