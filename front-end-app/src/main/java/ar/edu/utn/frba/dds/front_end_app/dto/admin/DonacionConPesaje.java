package ar.edu.utn.frba.dds.front_end_app.dto.admin;

import ar.edu.utn.frba.dds.front_end_app.dto.SubcategoriaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.BienResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.TipoDeEstado;
import java.time.LocalDate;
import java.util.List;

public record DonacionConPesaje(
    Long id,
    List<BienResponse> bienes,
    Double cantidadDonada,
    String descripcionGeneral,
    TipoDeEstado estado,
    LocalDate ultimaActualizacion,
    SubcategoriaResponse subcategoria,
    Long NecesidadAsignadaId,
    Long PeriodoAsignadoId,
    String fotoEntrega,
    String nombreEntidad,
    PesajeResponse pesaje
) {
}
