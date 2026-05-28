package ar.edu.utn.frba.dds.donacionesService.main.dtos.donacion;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.categorias.Subcategoria;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.estadoDonaciones.TipoDeEstado;

import java.time.LocalDate;
import java.util.List;

public record DonacionResponse(
    Long id,
    List<BienResponse> bienes,
    String descripcionGeneral,
    TipoDeEstado estado,
    LocalDate ultimaActulizacion,
    Subcategoria subcategoria
) {

}
