package ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes;

import ar.edu.utn.frba.dds.donacionesService.main.dtos.representante.RepresentanteDTO;

import java.util.List;

public record JuridicoCreateRequest(
    String razonSocial,
    String tipoJuridica,
    String rubro,
    List<MedioDeContactoDTO> contactos,
    List<RepresentanteDTO> representantes
) implements DonanteCreateRequest {
}
