package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Subcategoria {
    private Long id;
    private String nombre;
    private Categoria categoria;
    private String unidadDeMedida;

    public Subcategoria(String nombre, Categoria categoria, String unidadDeMedida) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.unidadDeMedida = unidadDeMedida;
    }

    public Boolean esIgual(Subcategoria subcategoria){
        if (subcategoria == null || this.nombre == null || subcategoria.getNombre() == null) {
            return false;
        }
        return this.nombre.equalsIgnoreCase(subcategoria.getNombre());
    }
}
