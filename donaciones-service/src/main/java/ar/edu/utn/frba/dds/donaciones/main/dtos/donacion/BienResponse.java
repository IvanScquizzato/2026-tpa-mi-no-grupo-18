package ar.edu.utn.frba.dds.donaciones.main.dtos.donacion;

public record BienResponse(String nombre, Double cantidad, String descripcion, String urlFoto) {
    public BienResponse(String nombre, Double cantidad, String descripcion) {
        this(nombre, cantidad, descripcion, null);
    }
}
