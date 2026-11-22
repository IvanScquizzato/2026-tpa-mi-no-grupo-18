package ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CoberturaDTO(Double porcentaje,
                           Boolean satisfecha,
                           Double restante) {
}
