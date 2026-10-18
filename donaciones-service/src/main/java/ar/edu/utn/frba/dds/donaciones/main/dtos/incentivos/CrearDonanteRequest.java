package ar.edu.utn.frba.dds.donaciones.main.dtos.incentivos;

import java.util.List;

public record CrearDonanteRequest(
    Long id,
    List<MedioDeContactoRequest> contactos
) {
    public record MedioDeContactoRequest(String tipo, String valor) {}
}
