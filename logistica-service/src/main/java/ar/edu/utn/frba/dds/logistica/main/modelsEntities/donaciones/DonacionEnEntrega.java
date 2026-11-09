package ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones;

import dev.morphia.annotations.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
public class DonacionEnEntrega {
  private Long id;
  private String subcategoria;
  private Double cantidad;
  private Double pesoKg;
  private Long donanteId;
}
