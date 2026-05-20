package ar.edu.utn.frba.dds.donacionesService.main.dtos.donacion;

import java.time.LocalDate;

public record BienRequest(
    String nombre,
    String descripcion,
    Integer cantidad,
    String unidadDeMedida,
    String subcategoria,
    String estado,
    LocalDate fechaVencimiento,
    String urlFoto
) {
}
