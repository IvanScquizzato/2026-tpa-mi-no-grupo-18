package ar.edu.utn.frba.dds.front_end_app.dto;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Un mes del gráfico de impacto, con clave {@code YYYY-MM}. */
public record PeriodoDonaciones(String periodo, int cantidad) {

    private static final DateTimeFormatter ETIQUETA =
            DateTimeFormatter.ofPattern("MMM yy", Locale.of("es", "AR"));

    public String etiquetaCorta() {
        try {
            return YearMonth.parse(periodo).format(ETIQUETA).replace(".", "");
        } catch (RuntimeException e) {
            return periodo;
        }
    }
}
