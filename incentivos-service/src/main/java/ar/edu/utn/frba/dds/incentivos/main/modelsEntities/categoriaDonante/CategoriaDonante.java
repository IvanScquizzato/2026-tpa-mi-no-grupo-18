package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.Mision;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaDonante {
    private String nombre;
    @JsonIgnore
    private Mision primeraMision;
    private Integer cantidadDeMisionesACompletar;
}
