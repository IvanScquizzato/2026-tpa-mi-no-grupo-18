package ar.edu.utn.frba.dds.front_end_app.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Espejo de {@code incentivos-service}: usado tanto para
 * {@code GET /incentivos/{id}/insignias} como para el campo anidado {@code insignia}
 * de {@link MisionResponse}. El campo {@code publicacion} solo viene informado
 * en el listado de insignias; en las misiones completadas queda en {@code null}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record InsigniaResponse(String descripcion, PublicacionResponse publicacion) {

  public InsigniaResponse(String descripcion) {
    this(descripcion, null);
  }
}
