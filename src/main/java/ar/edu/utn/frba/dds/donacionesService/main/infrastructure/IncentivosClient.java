package ar.edu.utn.frba.dds.donacionesService.main.infrastructure;

import ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes.DonanteResponse;

import java.time.LocalDate;

public interface IncentivosClient {
    void agregarDonacion(Long idDonante, Double cantidadBienes, String nombreSubcategoria, String nombreCategoria, LocalDate fecha, Long idEntidadBeneficiaria);
    void actualizarDonacion(Long idDonacion, String raonSocialEntidadBeneficiaria);
    void agregarDonante(DonanteResponse donante);
}
