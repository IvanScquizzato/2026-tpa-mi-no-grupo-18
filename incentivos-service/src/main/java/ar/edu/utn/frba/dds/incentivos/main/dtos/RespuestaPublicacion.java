package ar.edu.utn.frba.dds.incentivos.main.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RespuestaPublicacion(String estado, String evidenciaUrl) {
}
