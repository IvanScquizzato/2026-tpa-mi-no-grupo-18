package ar.edu.utn.frba.dds.front_end_app.dto;

public record InsigniaVistaDto(
        Long id,
        String nombre,
        String descripcion,
        String icono,
        String colorClase,
        boolean obtenida,
        boolean visiblePerfil,
        PublicacionVistaDto publicacion
) {

    public InsigniaVistaDto(
            Long id,
            String nombre,
            String descripcion,
            String icono,
            String colorClase,
            boolean obtenida,
            boolean visiblePerfil) {
        this(id, nombre, descripcion, icono, colorClase, obtenida, visiblePerfil, null);
    }
}
