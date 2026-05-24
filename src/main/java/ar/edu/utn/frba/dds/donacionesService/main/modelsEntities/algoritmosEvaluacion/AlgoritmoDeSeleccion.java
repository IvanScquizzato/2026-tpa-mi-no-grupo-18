package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.algoritmosEvaluacion;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;


import java.util.List;

public interface AlgoritmoDeSeleccion {

  public List<EntidadBeneficiaria> aplicarCriterioDeSelecion(Donacion donacion, List<EntidadBeneficiaria> entidadesBeneficiarias);
}
