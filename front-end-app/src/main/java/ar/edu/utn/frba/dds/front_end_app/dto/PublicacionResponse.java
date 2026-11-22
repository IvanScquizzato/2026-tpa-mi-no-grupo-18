package ar.edu.utn.frba.dds.front_end_app.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PublicacionResponse(
    String estado,
    Integer intentos,
    String evidenciaUrl,
    String ultimoError
) {
}
