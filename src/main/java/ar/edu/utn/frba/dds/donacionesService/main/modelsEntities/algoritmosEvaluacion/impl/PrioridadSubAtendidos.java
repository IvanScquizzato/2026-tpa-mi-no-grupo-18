package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.algoritmosEvaluacion.impl;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.algoritmosEvaluacion.AlgoritmoDeSeleccion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.necesidades.TipoDeNecesiadad;

import java.util.Comparator;
import java.util.List;

public class PrioridadSubAtendidos implements AlgoritmoDeSeleccion {

@Override
public List<EntidadBeneficiaria> aplicarCriterioDeSelecion(Donacion donacion, List<EntidadBeneficiaria> entidadesBeneficiarias){
  return entidadesBeneficiarias.stream()
      .sorted(Comparator.comparing((EntidadBeneficiaria entidadBeneficiaria) -> tieneNecesidadExtraordinaria(entidadBeneficiaria, donacion.getSubcategoria()))
          .reversed()
          .thenComparingInt(entidadBeneficiaria -> entidadBeneficiaria.ultimasDonacionesDelTrimestre().size()))
      .limit(10)
      .toList();
}

private boolean tieneNecesidadExtraordinaria(EntidadBeneficiaria entidadBeneficiaria, String subcategoria) {
  return entidadBeneficiaria.getNecesidades().stream()
      .anyMatch(necesidad -> necesidad.getSubcategoria().getNombre().equalsIgnoreCase(subcategoria)
          && necesidad.getTipoDeNecesiadad() == TipoDeNecesiadad.EXTRAORDINARIA);
}
}
