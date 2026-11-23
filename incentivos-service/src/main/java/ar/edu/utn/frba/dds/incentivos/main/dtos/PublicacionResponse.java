package ar.edu.utn.frba.dds.incentivos.main.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PublicacionResponse(
    String estado,
    Integer intentos,
    String evidenciaUrl,
    String ultimoError
) {
}
