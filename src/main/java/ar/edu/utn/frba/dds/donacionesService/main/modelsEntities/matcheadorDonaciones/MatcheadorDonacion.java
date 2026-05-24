package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.matcheadorDonaciones;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.algoritmosEvaluacion.AlgoritmoDeSeleccion;

import java.util.ArrayList;
import java.util.List;

public class MatcheadorDonacion {
  private final List<AlgoritmoDeSeleccion> algoritmosDeSeleccion;

  public MatcheadorDonacion(List<AlgoritmoDeSeleccion> estrategiasEvaluacion) {
    this.algoritmosDeSeleccion = estrategiasEvaluacion;
  }


  public List<EntidadBeneficiaria> seleccionarEntidad(Donacion donacion, List<EntidadBeneficiaria> entidadesBeneficiarias) {

    List<List<EntidadBeneficiaria>> resultadosDeSeleccion = algoritmosDeSeleccion.stream()
        .map(algoritmoDeSeleccion -> algoritmoDeSeleccion.aplicarCriterioDeSelecion(donacion,entidadesBeneficiarias))
        .toList();

    List<EntidadBeneficiaria> interseccionDeLosResultados = this.calcularInterseccion(resultadosDeSeleccion);

    if(!interseccionDeLosResultados.isEmpty()){
      return interseccionDeLosResultados;
    }else{
      return resultadosDeSeleccion.stream()
          .flatMap(List::stream)
          .distinct()
          .toList();
    }

  }

  private List<EntidadBeneficiaria> calcularInterseccion(List<List<EntidadBeneficiaria>> resultadosDeSeleccion) {
    if (resultadosDeSeleccion.isEmpty()) return new ArrayList<>();

    List<EntidadBeneficiaria> interseccion = new ArrayList<>(resultadosDeSeleccion.get(0));
    for(int i = 1; i < resultadosDeSeleccion.size(); i++){
      resultadosDeSeleccion.retainAll(resultadosDeSeleccion.get(i));
    }

    return interseccion;
  }


}
