package ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.MedioDeContacto;


import java.util.List;

public record  DonanteResponse (
    Long id,
    String nombre,
    List<MedioDeContacto> contactos,
    String tipo
){
}
