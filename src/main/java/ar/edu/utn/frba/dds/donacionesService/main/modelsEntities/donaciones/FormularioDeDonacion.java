package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormularioDeDonacion {
  private LocalDate fechaDeCreacion;
  private String descripcionGeneral;
  @Getter(lombok.AccessLevel.NONE)
  private List<Bien> bienes = new ArrayList<>();

  public void agregarBien(Bien bien) {
    this.bienes.add(bien);
  }

  public List<Bien> getBienes() {
    return this.bienes;
  }
}
