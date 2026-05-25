package ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes;

import java.util.List;

public record JuridicoCreateRequest(
    String razonSocial,
    String tipoJuridica,
    String rubro,
    List<MedioDeContactoDTO> contactos,
    List<RepresentanteDTO> representantes
) implements DonanteCreateRequest {
}
