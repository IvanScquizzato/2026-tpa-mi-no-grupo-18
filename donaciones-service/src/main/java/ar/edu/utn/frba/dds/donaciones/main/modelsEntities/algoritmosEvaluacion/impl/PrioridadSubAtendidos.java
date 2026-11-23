package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.algoritmosEvaluacion.impl;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.algoritmosEvaluacion.AlgoritmoDeSeleccion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;

import java.util.Comparator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PrioridadSubAtendidos implements AlgoritmoDeSeleccion {
    private static final Logger log = LoggerFactory.getLogger(PrioridadSubAtendidos.class);

    @Override
    public List<Necesidad> aplicarCriterioDeSelecion(Donacion donacion, List<Necesidad> necesidades) {
        if (donacion.getSubcategoria() == null) {
            log.warn("[Flujo 4] [PrioridadSubAtendidos] donacionId={} sin subcategoría asignada; se omite evaluación.", donacion.getId());
            return java.util.Collections.emptyList();
        }
        List<Necesidad> candidatas = necesidades.stream()
                .filter(n -> n.getSubcategoria() != null && donacion.getSubcategoria().esIgual(n.getSubcategoria()))
                .toList();
        List<Necesidad> resultado = candidatas.stream()
                .sorted(Comparator.comparingDouble(this::calcularPuntaje).reversed())
                .limit(10)
                .toList();
        log.debug("[Flujo 4] [PrioridadSubAtendidos] donacionId={} (subcategoría='{}'): {} candidatas compatibles -> top {} seleccionadas.",
                donacion.getId(), donacion.getSubcategoria().getNombre(), candidatas.size(), resultado.size());
        return resultado;
    }

    private Double calcularPuntaje(Necesidad necesidad){
        double factorDeSuevizado = 0.1;
        return 1/(factorDeSuevizado * necesidad.getDonacionesUltimoTrimestreDeEntidad().size());
    }
}
