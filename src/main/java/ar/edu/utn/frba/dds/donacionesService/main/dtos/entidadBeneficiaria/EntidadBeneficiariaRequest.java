package ar.edu.utn.frba.dds.donacionesService.main.dtos.entidadBeneficiaria;

import ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes.MedioDeContactoDTO;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.representante.RepresentanteDTO;

import java.util.List;

public record EntidadBeneficiariaRequest(
    String razonSocial,
    String tipoEntidad,
    String calle,
    Integer altura,
    List<MedioDeContactoDTO> contactos,
    List<RepresentanteDTO> representantes
) {
}
