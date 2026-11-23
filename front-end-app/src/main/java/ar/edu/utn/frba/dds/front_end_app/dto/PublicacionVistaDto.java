package ar.edu.utn.frba.dds.front_end_app.dto;

public record PublicacionVistaDto(
    String estado,
    Integer intentos,
    String evidenciaUrl,
    String ultimoError
) {
}
