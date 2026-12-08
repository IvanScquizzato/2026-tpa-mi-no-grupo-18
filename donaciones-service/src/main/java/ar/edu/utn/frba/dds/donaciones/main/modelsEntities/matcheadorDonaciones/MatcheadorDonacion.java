package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.matcheadorDonaciones;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.algoritmosEvaluacion.AlgoritmoDeSeleccion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MatcheadorDonacion {
    private static final Logger log = LoggerFactory.getLogger(MatcheadorDonacion.class);
    private final List<AlgoritmoDeSeleccion> algoritmosDeSeleccion;

    public MatcheadorDonacion(List<AlgoritmoDeSeleccion> estrategiasEvaluacion) {
        this.algoritmosDeSeleccion = estrategiasEvaluacion;
    }
    public MatcheoSugerido seleccionarNecesidad(Donacion donacion, List<Necesidad> necesidades) {
        log.debug("[Flujo 4] Matcheador evaluando donacionId={} (subcategoría={}) contra {} necesidades usando {} algoritmo(s).",
                donacion != null ? donacion.getId() : null,
                (donacion != null && donacion.getSubcategoria() != null) ? donacion.getSubcategoria().getNombre() : "null",
                necesidades != null ? necesidades.size() : 0,
                algoritmosDeSeleccion.size());

        List<List<Necesidad>> resultadosDeSeleccion = algoritmosDeSeleccion.stream()
                .map(algoritmoDeSeleccion -> algoritmoDeSeleccion.aplicarCriterioDeSelecion(donacion,necesidades))
                .toList();

        List<Necesidad> interseccionDeLosResultados = this.calcularInterseccion(resultadosDeSeleccion);

        List<Necesidad> seleccionFinal;
        String estrategia;

        if(!interseccionDeLosResultados.isEmpty()){
            seleccionFinal = interseccionDeLosResultados;
            estrategia = "intersección";
        }else{
            seleccionFinal = resultadosDeSeleccion.stream()
                    .flatMap(List::stream)
                    .distinct()
                    .toList();
            estrategia = "unión";
        }

        if (seleccionFinal.isEmpty()) {
            log.warn("[Flujo 4] Matcheador no encontró necesidades compatibles para donacionId={} (subcategoría={}).",
                    donacion != null ? donacion.getId() : null,
                    (donacion != null && donacion.getSubcategoria() != null) ? donacion.getSubcategoria().getNombre() : "null");
        } else {
            log.debug("[Flujo 4] Matcheador completado para donacionId={}: estrategia={}, intersección={}, seleccionFinal={}.",
                    donacion != null ? donacion.getId() : null, estrategia, interseccionDeLosResultados.size(), seleccionFinal.size());
        }

        return new MatcheoSugerido(donacion, seleccionFinal);
    }
    private List<Necesidad> calcularInterseccion(List<List<Necesidad>> resultadosDeSeleccion) {
        if (resultadosDeSeleccion.isEmpty()) return new ArrayList<>();

        List<Necesidad> interseccion = new ArrayList<>(resultadosDeSeleccion.getFirst());
        for(int i = 1; i < resultadosDeSeleccion.size(); i++){
            interseccion.retainAll(resultadosDeSeleccion.get(i));
        }

        return interseccion;
    }
}
