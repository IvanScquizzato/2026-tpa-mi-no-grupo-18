package ar.edu.utn.frba.dds.donacionesService.main.dtos.entidadBeneficiaria;

import ar.edu.utn.frba.dds.donacionesService.main.dtos.representante.RepresentanteDTO;

import java.util.List;

public record EntidadBeneficiariaResponse(
    Long id,
    String razonSocial,
    String tipoEntidad,
    List<RepresentanteDTO> representantes,
    List<NecesidadDto> necesidades
) {
}
