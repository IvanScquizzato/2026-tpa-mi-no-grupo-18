package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.algoritmosEvaluacion.impl;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.algoritmosEvaluacion.AlgoritmoDeSeleccion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;

import java.util.Comparator;
import java.util.List;

public class PrioridadSubAtendidos implements AlgoritmoDeSeleccion {

@Override
public List<EntidadBeneficiaria> aplicarCriterioDeSelecion(Donacion donacion, List<EntidadBeneficiaria> entidadesBeneficiarias){
  return entidadesBeneficiarias.stream()
      .sorted(Comparator.comparing(entidadBeneficiaria -> entidadBeneficiaria.ultimasDonacionesDelTrimestre().size()))
      .limit(10)
      .toList();
}
}
