package ar.edu.utn.frba.dds.front_end_app.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Map;

/** Espejo de {@code GET /incentivos/{id}/metricas} (incentivos-service). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MetricasResponse(
        Number totalHistoricoDonaciones,
        Number posicionRanking,
        Map<String, Number> donacionesPorPeriodo,
        Map<String, Number> comparacionDeMeses,
        Number organizacionesQueAyudo
) {
}
