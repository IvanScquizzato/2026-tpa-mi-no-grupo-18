package ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria;

import java.time.Period;

public record NecesidadDto(Long id, String subcategoria, String tipoNecesidad, Double cantidad,Double cantidadDonada ,Period periodoRecurrencia) {
}
