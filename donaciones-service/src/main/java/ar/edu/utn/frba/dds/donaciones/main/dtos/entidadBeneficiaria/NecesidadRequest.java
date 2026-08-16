package ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record NecesidadRequest(
    String subcategoria,
    Double cantidad,
    String unidadDeMedida,
    String descripcion,
    String tipoNecesidad, // RECURRENTE / EXTRAORDINARIA
    String periodo, // ISO-8601 duration (ej: P1M)
    LocalDate inicioRecurrencia
) {
}
