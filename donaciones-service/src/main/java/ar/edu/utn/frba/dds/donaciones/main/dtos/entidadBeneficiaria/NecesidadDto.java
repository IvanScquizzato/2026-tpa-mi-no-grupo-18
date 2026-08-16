package ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

public record NecesidadDto(
    Long id,
    String subcategoria,
    String tipoNecesidad,
    Double cantidad,
    Double cantidadDonada,
    Period periodoRecurrencia,
    LocalDate inicioRecurrencia,
    List<PeriodoDto> historialDePeriodos
) {
}
