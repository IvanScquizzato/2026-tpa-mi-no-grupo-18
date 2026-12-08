package ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria;

public record CoberturaDto(
    Double porcentaje,
    Boolean satisfecha,
    Double restante
) {
}
