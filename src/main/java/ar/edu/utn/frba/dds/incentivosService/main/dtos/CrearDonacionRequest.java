package ar.edu.utn.frba.dds.incentivosService.main.dtos;

import java.time.LocalDate;

public record CrearDonacionRequest(Long idDonacion,Long idDonante, LocalDate fechaCreacion, Double CantidadDeBien, String subcategoria, String categoria, Long entidadBeneficiaria) {
}
