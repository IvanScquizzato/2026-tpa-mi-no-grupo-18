package ar.edu.utn.frba.dds.donaciones.main.events.dtos;

import java.util.Set;

public record InicioRutaEventDto(Long rutaId, Set<String> entidadBeneficiariaRazonSocial, Set<Long> donantesId ) {
}
