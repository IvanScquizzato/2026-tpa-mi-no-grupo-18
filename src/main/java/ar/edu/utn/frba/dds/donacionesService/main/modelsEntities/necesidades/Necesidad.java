package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.necesidades;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.categorias.Subcategoria;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Period;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Necesidad {
    private Long id;
    private Integer Cantidad;
    private LocalDate fechaCreacion;
    private Subcategoria subcategoria;
    private String descripcion;
    private TipoDeNecesiadad tipoDeNecesiadad;
    private String UnidadDeMedida;
    private Period periodoCorrespondiente;
}
