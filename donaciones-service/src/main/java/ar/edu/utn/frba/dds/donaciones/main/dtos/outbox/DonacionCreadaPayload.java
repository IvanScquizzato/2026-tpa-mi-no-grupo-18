package ar.edu.utn.frba.dds.donaciones.main.dtos.outbox;

import java.time.LocalDate;

public record DonacionCreadaPayload(
    Long idDonacion,
    Long idDonante,
    Double cantidadBienes,
    String nombreSubcategoria,
    String nombreCategoria,
    LocalDate fecha,
    Long idEntidadBeneficiaria) {
}
