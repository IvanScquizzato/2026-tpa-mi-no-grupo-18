package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.algoritmosEvaluacion;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.necesidades.Necesidad;

import java.util.List;

public interface AlgoritmoDeSeleccion {
    public List<Necesidad> aplicarCriterioDeSelecion(Donacion donacion, List<Necesidad> necesidades);
}
