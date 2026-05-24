package ar.edu.utn.frba.dds.donacionesService.main.dtos.entidadBeneficiaria;

import java.time.LocalDate;

public record NecesidadRequest(
    String subcategoria,
    Integer cantidad,
    String unidadDeMedida,
    String descripcion,
    String tipoNecesidad, // RECURRENTE / EXTRAORDINARIA
    String periodo // ISO-8601 duration (ej: P1M)
) {
}
