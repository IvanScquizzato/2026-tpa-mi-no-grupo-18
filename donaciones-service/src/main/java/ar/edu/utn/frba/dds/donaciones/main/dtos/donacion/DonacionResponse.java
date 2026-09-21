package ar.edu.utn.frba.dds.donaciones.main.dtos.donacion;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.TipoDeEstado;

import java.time.LocalDate;
import java.util.List;

public record DonacionResponse(
    Long id,
    List<BienResponse> bienes,
    String descripcionGeneral,
    TipoDeEstado estado,
    LocalDate ultimaActualizacion,
    Subcategoria subcategoria,
    Long NecesidadAsignadaId,
    Long PeriodoAsignadoId
) {

}
