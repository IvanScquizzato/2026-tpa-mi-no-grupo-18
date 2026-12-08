package ar.edu.utn.frba.dds.logistica.main.events.dto;

import java.util.List;

public record InicioRutaEventDto(Long rutaId, List<MensajeEntidadBeneficiariaDto> mensajeEntidadesBeneficiarias, List<MensajeDonanteDto> mensajeDonantes) {
}
