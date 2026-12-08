package ar.edu.utn.frba.dds.donaciones.main.dtos.donacion;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.TipoDeEstado;
import java.util.List;

/**
 * Filtro dinamico de donaciones (usado por la interfaz GraphQL). Todos los
 * campos son opcionales: uno nulo o vacio no restringe el resultado.
 * Las fechas llegan en formato ISO yyyy-MM-dd.
 */
public record DonacionFiltro(
    Long idDonante,
    TipoDeEstado estado,
    List<Long> categoriaIds,
    List<Long> subcategoriaIds,
    Long idNecesidad,
    String fechaDesde,
    String fechaHasta
) {
}
