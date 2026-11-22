package ar.edu.utn.frba.dds.front_end_app.dto;

import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.PeriodoDTO;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

/**
 * Necesidad tal como la muestran misNecesidades y detalleNecesidad.
 * {@code cobertura} es {@code null} cuando el backend no la envia
 * (el template muestra "Sin datos de cobertura").
 */
public record NecesidadVistaDto(
        Long id,
        String tipoNecesidad,
        String subcategoriaNombre,
        String unidadDeMedida,
        double cantidad,
        double cantidadDonada,
        Period periodoRecurrencia,
        LocalDate proximoReinicio,
        String tiempoParaProximoReinicio,
        List<PeriodoDTO> historialDePeriodos,
        CoberturaVistaDto cobertura
) {
}
