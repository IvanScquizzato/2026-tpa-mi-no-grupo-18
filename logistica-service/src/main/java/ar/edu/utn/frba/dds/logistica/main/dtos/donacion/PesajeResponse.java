package ar.edu.utn.frba.dds.logistica.main.dtos.donacion;

public record PesajeResponse(
    Double pesoKg,
    Double volumen,
    Long idDonacion
) {
}
