package ar.edu.utn.frba.dds.front_end_app.dto;

import java.util.List;

/** Datos ya ordenados y listos para renderizar la vista Mi impacto. */
public record ImpactoVistaDto(
        int totalHistoricoDonaciones,
        int organizacionesAyudadas,
        int posicionRanking,
        String etiquetaRanking,
        List<PeriodoDonaciones> periodos,
        List<PeriodoDonaciones> comparacion
) {

    public boolean sinDonaciones() {
        return totalHistoricoDonaciones == 0;
    }

    public boolean tieneRanking() {
        return posicionRanking > 0;
    }

    public boolean tieneComparacion() {
        return comparacion != null && !comparacion.isEmpty();
    }

    public PeriodoDonaciones comparacionAnterior() {
        return comparacion == null || comparacion.isEmpty() ? null : comparacion.get(0);
    }

    public PeriodoDonaciones comparacionActual() {
        return comparacion == null || comparacion.isEmpty()
                ? null
                : comparacion.get(comparacion.size() - 1);
    }

    public int variacionComparacion() {
        PeriodoDonaciones anterior = comparacionAnterior();
        PeriodoDonaciones actual = comparacionActual();
        return anterior == null || actual == null ? 0 : actual.cantidad() - anterior.cantidad();
    }

    public String variacionTexto() {
        int variacion = variacionComparacion();
        return variacion > 0 ? "+" + variacion : String.valueOf(variacion);
    }

    public int maximoPeriodo() {
        return periodos == null
                ? 0
                : periodos.stream()
                        .mapToInt(PeriodoDonaciones::cantidad)
                        .max()
                        .orElse(0);
    }
}
