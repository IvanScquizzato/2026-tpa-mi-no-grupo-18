package ar.edu.utn.frba.dds.front_end_app.dto;

/**
 * Cobertura lista para mostrar. El porcentaje ya viene truncado a entero
 * (con minimo 1% si hay algo donado), asi nunca contradice al estado.
 */
public record CoberturaVistaDto(
        int porcentaje,
        boolean satisfecha,
        double restante
) {
}
