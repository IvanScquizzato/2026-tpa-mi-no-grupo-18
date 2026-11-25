package ar.edu.utn.frba.dds.donaciones.main.dtos.outbox;

import java.time.LocalDate;

public record AsignacionPayload(
    Long idDonacion,
    Long idDonante,
    String subcategoria,
    Double cantidad,
    LocalDate fechaVencimiento,
    String razonSocialEntidad,
    Long idEntidad,
    Long idEntidadUsuario,
    String direccionEntidad,
    Double latitud,
    Double longitud) {
}
