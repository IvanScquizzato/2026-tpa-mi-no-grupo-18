package ar.edu.utn.frba.dds.incentivos.main.dtos;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.ProgresoMision;

import java.time.LocalDate;
import java.util.List;

public record DonanteResponse(
    Long id,
    Long idDonanteDonacionesService,
    List<DonacionDto> donaciones,
    CategoriaDonanteDto categoria,
    List<Insignia> insignias,
    List<MisionResponse> misionesCompletadas,
    MisionDto misionActual,
    List<CategoriaCompletadaDto> categoriasCompletadas,
    ProgresoMision progresoMisionActual,
    List<MedioDeContactoDto> medioContacto,
    LocalDate fechaInicioMisionActual,
    Integer cantidadDeEntidadesQueAyudo
) {}
