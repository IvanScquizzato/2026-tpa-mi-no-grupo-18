package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProgresoMision {
    private Double progreso;
    private Double cantidadActual;
    private Double cantidadObjetivo;
}
