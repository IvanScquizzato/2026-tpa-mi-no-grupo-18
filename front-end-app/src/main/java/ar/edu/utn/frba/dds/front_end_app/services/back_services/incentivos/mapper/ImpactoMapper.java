package ar.edu.utn.frba.dds.front_end_app.services.back_services.incentivos.mapper;

import ar.edu.utn.frba.dds.front_end_app.dto.ImpactoVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.MetricasResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.PeriodoDonaciones;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Convierte las métricas crudas de incentivos-service en el modelo de la vista
 * Mi impacto: períodos ordenados, últimos doce meses y etiqueta de ranking.
 */
public final class ImpactoMapper {

    private static final int MESES_GRAFICO = 12;
    private static final String RANKING_DISPONIBLE = "Último ranking";
    private static final String SIN_RANKING = "Sin ranking";

    private ImpactoMapper() {
    }

    public static ImpactoVistaDto aVista(MetricasResponse metricas) {
        Objects.requireNonNull(metricas, "metricas");

        List<PeriodoDonaciones> periodos = ordenar(metricas.donacionesPorPeriodo());
        List<PeriodoDonaciones> ultimos = ultimosMeses(periodos);
        int posicion = intOrZero(metricas.posicionRanking());

        return new ImpactoVistaDto(
                intOrZero(metricas.totalHistoricoDonaciones()),
                intOrZero(metricas.organizacionesQueAyudo()),
                posicion,
                posicion > 0 ? RANKING_DISPONIBLE : SIN_RANKING,
                ultimos,
                ordenar(metricas.comparacionDeMeses())
        );
    }

    private static List<PeriodoDonaciones> ordenar(Map<String, Number> mapa) {
        if (mapa == null || mapa.isEmpty()) {
            return List.of();
        }
        return mapa.entrySet().stream()
                .filter(entry -> entry.getKey() != null && entry.getValue() != null)
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new PeriodoDonaciones(entry.getKey(), entry.getValue().intValue()))
                .toList();
    }

    private static List<PeriodoDonaciones> ultimosMeses(List<PeriodoDonaciones> periodos) {
        if (periodos.size() <= MESES_GRAFICO) {
            return periodos;
        }
        return List.copyOf(periodos.subList(periodos.size() - MESES_GRAFICO, periodos.size()));
    }

    private static int intOrZero(Number numero) {
        return numero == null ? 0 : numero.intValue();
    }
}
