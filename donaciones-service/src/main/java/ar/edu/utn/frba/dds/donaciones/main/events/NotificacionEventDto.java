package ar.edu.utn.frba.dds.donaciones.main.events;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;

public record NotificacionEventDto(MedioDeContacto medioDeContacto, String mensaje) {
}
