package ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria;

import ar.edu.utn.frba.dds.donaciones.main.dtos.categoria.SubcategoriaSimpleResponse;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

public record NecesidadDto(
    Long id,
    SubcategoriaSimpleResponse subcategoria,
    String tipoNecesidad,
    Double cantidad,
    Double cantidadDonada,
    Period periodoRecurrencia,
    LocalDate inicioRecurrencia,
    List<PeriodoDto> historialDePeriodos
) {
}
