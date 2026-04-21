package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.necesidades;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.categorias.Subcategoria;

abstract public class Necesidad {
    protected Subcategoria subcategoria;
    protected String descripcion;
    protected Number cantidadAcumulada;
}
