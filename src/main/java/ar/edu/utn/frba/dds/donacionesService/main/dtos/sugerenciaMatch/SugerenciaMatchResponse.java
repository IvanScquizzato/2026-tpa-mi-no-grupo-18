package ar.edu.utn.frba.dds.donacionesService.main.dtos.sugerenciaMatch;


import ar.edu.utn.frba.dds.donacionesService.main.dtos.entidadBeneficiaria.EntidadResponseMatcheador;

import java.time.LocalDate;
import java.util.List;

public record SugerenciaMatchResponse(
    Long id,
    Long idDonacion,
    List<EntidadResponseMatcheador> entidadBeneficiariaResponses,
    Boolean yaFueSeleccionadoPorElAdministrador
) {

}
