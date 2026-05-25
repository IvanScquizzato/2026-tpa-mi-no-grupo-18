package ar.edu.utn.frba.dds.incentivosService.main.dtos;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.mision.Mision;

import java.time.LocalDate;
import java.util.List;

public record MisionResponse(
        Insignia insignia,
        List<Donacion> donaciones,
        LocalDate fecha
) {
    public static MisionResponse from(Mision mision) {
        return new MisionResponse(
                mision.getInsignia(),
                mision.getDonacionesParaEstaMision(),
                mision.getFechaDeComplecion()
        );
    }
}
