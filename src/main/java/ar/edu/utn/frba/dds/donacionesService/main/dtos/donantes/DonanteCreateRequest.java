package ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.Humana;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.Juridica;

public record DonanteCreateRequest (Humana datosDePersona, Juridica datosDeLaPersonaRepresentada)
{

}
