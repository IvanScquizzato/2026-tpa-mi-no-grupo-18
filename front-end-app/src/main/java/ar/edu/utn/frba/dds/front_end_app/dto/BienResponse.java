package ar.edu.utn.frba.dds.front_end_app.dto;

public record BienResponse(String nombre, Double cantidad, String descripcion, String urlFoto) {
    public BienResponse(String nombre, Double cantidad, String descripcion) {
        this(nombre, cantidad, descripcion, null);
    }
}
