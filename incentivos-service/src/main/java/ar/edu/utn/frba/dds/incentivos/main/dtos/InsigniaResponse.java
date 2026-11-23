package ar.edu.utn.frba.dds.incentivos.main.dtos;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Insignia;

public record InsigniaResponse(
        String descripcion,
        PublicacionResponse publicacion
) {
    public InsigniaResponse(String descripcion) {
        this(descripcion, null);
    }

    public static InsigniaResponse from(Insignia insignia) {
        return new InsigniaResponse(insignia.getDescripcion());
    }

    public static InsigniaResponse from(Insignia insignia, PublicacionResponse publicacion) {
        return new InsigniaResponse(insignia.getDescripcion(), publicacion);
    }
}
