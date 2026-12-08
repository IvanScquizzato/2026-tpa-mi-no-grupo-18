package ar.edu.utn.frba.dds.donaciones.main.events.dtos;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;

public record InicioRutaEventDtoSalida(
    MedioDeContacto medioDeContacto,
    String mensaje,
    Long idUsuarioAuth,
    String tipoDestinatario,
    String nombre,
    Long eventoOrigenId
) {
    public InicioRutaEventDtoSalida(MedioDeContacto medioDeContacto, String mensaje) {
        this(medioDeContacto, mensaje, null, "PERSONA_FISICA", "", null);
    }

    public InicioRutaEventDtoSalida(MedioDeContacto medioDeContacto, String mensaje, Long idUsuarioAuth,
                                    String tipoDestinatario, String nombre) {
        this(medioDeContacto, mensaje, idUsuarioAuth, tipoDestinatario, nombre, null);
    }
}
