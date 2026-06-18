package ar.edu.utn.frba.dds.donaciones.main.dtos.representante;

import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.MedioDeContactoDTO;

public record RepresentanteDTO(
    String nombre,
    MedioDeContactoDTO contacto
) {
}
