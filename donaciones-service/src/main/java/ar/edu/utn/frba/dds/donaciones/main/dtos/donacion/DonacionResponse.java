package ar.edu.utn.frba.dds.donaciones.main.dtos.donacion;

import ar.edu.utn.frba.dds.donaciones.main.dtos.categoria.SubcategoriaResponse;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.main.dtos.categoria.SubcategoriaResponse;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.TipoDeEstado;

import java.time.LocalDate;
import java.util.List;

public record DonacionResponse(
    Long id,
    List<BienResponse> bienes,
    Double cantidadDonada,
    String descripcionGeneral,
    TipoDeEstado estado,
    LocalDate ultimaActualizacion,
    SubcategoriaResponse subcategoria,
    Long NecesidadAsignadaId,
    Long PeriodoAsignadoId
) {

}
