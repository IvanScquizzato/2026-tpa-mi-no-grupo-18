package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.categorias;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Categoria {
    private String nombre;
    @Getter(lombok.AccessLevel.NONE)
    private List<Subcategoria> subcategorias = new ArrayList<>();

    public void agregarSubcategoria(Subcategoria subcategoria) {
        this.subcategorias.add(subcategoria);
    }

    public List<Subcategoria> getSubcategorias() {
        return this.subcategorias;
    }
}
