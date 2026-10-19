package ar.edu.utn.frba.dds.notificacion.main.events.dto;

import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.medioDeContacto.MedioDeContacto;

public record NotificacionDonanteEntidadDto(MedioDeContacto medioDeContacto, String mensaje) {
}
