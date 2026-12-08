package ar.edu.utn.frba.dds.front_end_app.dto.admin;

public record PesajeResponse(
    Double pesoKg,
    Double volumen,
    Long idDonacion
) {
}
