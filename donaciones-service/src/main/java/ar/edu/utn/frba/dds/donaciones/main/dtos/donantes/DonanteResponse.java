package ar.edu.utn.frba.dds.donaciones.main.dtos.donantes;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;


import java.util.List;

public record  DonanteResponse (
    Long id,
    String nombre,
    List<MedioDeContactoDTO> contactos,
    String tipo,
    Boolean estaActivo
){
}

