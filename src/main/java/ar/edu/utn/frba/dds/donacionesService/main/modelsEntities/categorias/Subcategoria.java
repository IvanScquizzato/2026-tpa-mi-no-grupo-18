package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.categorias;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Subcategoria {
    private String nombre;
    private Categoria categoria;

    public Boolean esIgual(Subcategoria subcategoria){
        return this.nombre.equalsIgnoreCase(subcategoria.getNombre());
    }
}
