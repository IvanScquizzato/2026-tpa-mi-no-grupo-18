package ar.edu.utn.frba.dds.donacionesService.main.dtos.entidadBeneficiaria;

import java.time.Period;

public record NecesidadDto(Long id, String subcategoria, String tipoNecesidad, Integer cantidad ,Period periodoRecurrencia) {
}
