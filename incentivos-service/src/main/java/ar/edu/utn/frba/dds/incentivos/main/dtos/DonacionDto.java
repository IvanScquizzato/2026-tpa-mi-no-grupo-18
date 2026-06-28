package ar.edu.utn.frba.dds.incentivos.main.dtos;

import java.time.LocalDate;

public record DonacionDto(
    Long id,
    LocalDate fecha,
    Integer cantidadDeBien,
    String categoria,
    LocalDate fechaDeRecepcion,
    Long idDonante,
    Boolean fueRecibida,
    String nombreDeLaEntidadQueRecibe
) {}
