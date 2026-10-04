package ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria;

import ar.edu.utn.frba.dds.front_end_app.dto.SubcategoriaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonacionResponse;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

public record NecesidadDTO(Long id,
                           SubcategoriaResponse subcategoria,
                           String tipoNecesidad,
                           Double cantidad,
                           Double cantidadDonada,
                           Period periodoRecurrencia,
                           LocalDate inicioRecurrencia,
                           LocalDate proximoReinicio,
                           String tiempoParaProximoReinicio,
                           List<DonacionResponse> donacionesAsignadas,
                           List<PeriodoDTO> historialDePeriodos) {
}
