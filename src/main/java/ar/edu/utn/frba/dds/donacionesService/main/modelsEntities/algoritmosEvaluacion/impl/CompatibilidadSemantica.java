package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.algoritmosEvaluacion.impl;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.algoritmosEvaluacion.AlgoritmoDeSeleccion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.necesidades.Necesidad;

import java.util.Comparator;
import java.util.List;

public class CompatibilidadSemantica implements AlgoritmoDeSeleccion {

  @Override
  public List<EntidadBeneficiaria> aplicarCriterioDeSelecion(Donacion donacion, List<EntidadBeneficiaria> entidadesBeneficiarias){
    return entidadesBeneficiarias.stream()
        .filter(entidadBeneficiaria -> this.tieneNecesidadCompatible(entidadBeneficiaria, donacion.getSubcategoria(), donacion.getBienes().get(0).getUnidadDeMedida()))
        .sorted(Comparator.comparing(entidadBeneficiaria -> this.matcheoDeCantidad(entidadBeneficiaria, donacion.getSubcategoria(), donacion.getCantidad())))
        .limit(10)
        .toList();

  }

  private int matcheoDeCantidad(EntidadBeneficiaria entidadBeneficiaria, String subcategoria ,Integer cantidad) {
    return entidadBeneficiaria.getNecesidades()
        .stream().filter(necesidad -> this.tienenMismaSubcategoria(necesidad,subcategoria))
        .mapToInt(necesidad-> Math.abs(necesidad.getCantidad() - cantidad))
        .min()
        .orElse(Integer.MAX_VALUE);
  }

  private boolean tieneNecesidadCompatible(EntidadBeneficiaria entidad,String subcategoria,String unidadDonada){
    return entidad.getNecesidades().stream()
        .anyMatch(necesidad -> this.tienenMismaSubcategoria(necesidad,subcategoria) && necesidad.getUnidadDeMedida().equalsIgnoreCase(unidadDonada));
  }

  private boolean tienenMismaSubcategoria(Necesidad necesidad,String subcategoria){
    return necesidad.getSubcategoria().getNombre().equalsIgnoreCase(subcategoria);
  }
}
