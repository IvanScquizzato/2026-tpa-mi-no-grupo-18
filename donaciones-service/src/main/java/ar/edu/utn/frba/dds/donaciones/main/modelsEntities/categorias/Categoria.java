package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias;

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
    private Long id;
    private String nombre;
    @Getter(lombok.AccessLevel.NONE)
    private List<Subcategoria> subcategorias = new ArrayList<>();


    public void agregarSubcategoria(Subcategoria subcategoria) {
        if (this.subcategorias == null) {
            this.subcategorias = new ArrayList<>();
        }
        this.subcategorias.add(subcategoria);
        if (subcategoria != null) {
            subcategoria.setCategoria(this);
        }
    }

    public List<Subcategoria> getSubcategorias() {
        if (this.subcategorias == null) {
            this.subcategorias = new ArrayList<>();
        }
        return this.subcategorias;
    }
}
