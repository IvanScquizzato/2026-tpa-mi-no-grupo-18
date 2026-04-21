package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.categorias;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class Subcategoria {
    private String nombre;
    private UnidadDeMedida unidad;
    private Categoria categoria;

}
