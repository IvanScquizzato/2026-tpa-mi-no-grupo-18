package ar.edu.utn.frba.dds.donacionesService.main.dtos.representante;

import ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes.MedioDeContactoDTO;

public record RepresentanteDTO(
    String nombre,
    MedioDeContactoDTO contacto
) {
}
