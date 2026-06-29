package ar.edu.utn.frba.dds.logistica.main.events.dto;

import java.util.Set;

public record InicioRutaEventDto(Long rutaId, Set<String> entidadesBeneficiariasRazonSocial, Set<Long> donantesId) {
}
