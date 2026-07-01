package ar.edu.utn.frba.dds.incentivos.main.dtos;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Insignia;

public record MisionDto(
    String nombre,
    Insignia insignia
) {}
