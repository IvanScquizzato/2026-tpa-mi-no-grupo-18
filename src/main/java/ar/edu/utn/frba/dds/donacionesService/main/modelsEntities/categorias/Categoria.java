package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.categorias;

import lombok.AllArgsConstructor;

import java.util.List;

@AllArgsConstructor
public class Categoria {
    private String nombre;
    private List<Subcategoria> subcategorias;
}
