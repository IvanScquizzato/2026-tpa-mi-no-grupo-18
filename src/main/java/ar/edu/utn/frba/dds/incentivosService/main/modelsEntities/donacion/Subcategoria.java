package ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion;

import lombok.Data;
import lombok.Getter;
@Data
public class Subcategoria {
    String nombre;
    @Getter
    Categoria categoria;
}
