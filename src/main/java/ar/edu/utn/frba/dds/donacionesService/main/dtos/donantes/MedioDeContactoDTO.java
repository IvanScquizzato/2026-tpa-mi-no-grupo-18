package ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.TipoDeContacto;

public record MedioDeContactoDTO(
    TipoDeContacto tipo,
    String valor
) {
}
