package ar.edu.utn.frba.dds.notificacion.main.events.dto;

import java.util.Set;

public record InicioRutaEvent(Long rutaId, Set<String> entidadBeneficiariaRazonSocial, Set<Long> donantesId ) {
}
