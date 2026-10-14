package ar.edu.utn.frba.dds.front_end_app.dto;

public record BienRequest(
        String nombre,
        String descripcion,
        Double cantidad,
        String unidadDeMedida,
        Long subcategoriaId
) {
  public BienRequest(String nombre, Double cantidad, String unidadDeMedida, Long subcategoriaId) {
    this(nombre, null, cantidad, unidadDeMedida, subcategoriaId);
  }
}
