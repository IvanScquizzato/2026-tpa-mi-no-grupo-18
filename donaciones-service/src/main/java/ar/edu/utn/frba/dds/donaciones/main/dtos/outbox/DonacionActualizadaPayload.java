package ar.edu.utn.frba.dds.donaciones.main.dtos.outbox;

public record DonacionActualizadaPayload(
    Long idDonacion,
    String razonSocialEntidadBeneficiaria) {
}
