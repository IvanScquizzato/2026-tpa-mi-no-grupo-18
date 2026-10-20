package ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria;

import ar.edu.utn.frba.dds.donaciones.main.dtos.categoria.SubcategoriaResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.categoria.SubcategoriaSimpleResponse;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

public record NecesidadDto(
    Long id,
    SubcategoriaResponse subcategoria,
    String tipoNecesidad,
    Double cantidad,
    Double cantidadDonada,
    Period periodoRecurrencia,
    LocalDate inicioRecurrencia,
    LocalDate proximoReinicio,
    String tiempoParaProximoReinicio,
    List<DonacionResponse> donacionesAsignadas,
    List<PeriodoDto> historialDePeriodos
) {
}
