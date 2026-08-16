package ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria;

import java.time.LocalDate;

public record PeriodoDto (
    Long id,
    LocalDate fechaInicio,
    LocalDate fechaFin,
    Double cantidadDonada
){
}
