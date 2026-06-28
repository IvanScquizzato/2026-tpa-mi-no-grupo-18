package ar.edu.utn.frba.dds.incentivos.main.dtos;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionCompletada;

import java.time.LocalDate;

public record MisionResponse(
        Insignia insignia,
        LocalDate fecha
) {
    public static MisionResponse from(MisionCompletada mision) {
        return new MisionResponse(
                mision.getInsigniaOtorgada(),
                mision.getFechaDeComplecion()
        );
    }
}
