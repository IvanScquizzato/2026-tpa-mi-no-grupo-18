package ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria;

public record NecesidadRequest(
    Long subcategoriaId,
    String subcategoria,
    Double cantidad,
    String unidadDeMedida,
    String descripcion,
    String tipoNecesidad, // RECURRENTE / EXTRAORDINARIA
    String periodo // ISO-8601 duration (ej: P1M)
) {
    public NecesidadRequest(Long subcategoriaId, Double cantidad, String unidadDeMedida, String descripcion, String tipoNecesidad, String periodo) {
        this(subcategoriaId, null, cantidad, unidadDeMedida, descripcion, tipoNecesidad, periodo);
    }

    public NecesidadRequest(String subcategoria, Double cantidad, String unidadDeMedida, String descripcion, String tipoNecesidad, String periodo) {
        this(null, subcategoria, cantidad, unidadDeMedida, descripcion, tipoNecesidad, periodo);
    }
}

