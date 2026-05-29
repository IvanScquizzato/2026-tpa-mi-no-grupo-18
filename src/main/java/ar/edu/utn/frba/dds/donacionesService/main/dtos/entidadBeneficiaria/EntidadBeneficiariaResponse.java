package ar.edu.utn.frba.dds.donacionesService.main.dtos.entidadBeneficiaria;

import ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes.MedioDeContactoDTO;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.representante.RepresentanteDTO;

import java.util.List;

public record EntidadBeneficiariaResponse(
    Long id,
    String razonSocial,
    String tipo,
    List<MedioDeContactoDTO> contactos,
    List<RepresentanteDTO> representantes,
    List<NecesidadDto> necesidades
) {
}

