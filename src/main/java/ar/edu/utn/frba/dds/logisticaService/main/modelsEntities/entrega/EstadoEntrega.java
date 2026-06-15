package ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.entrega;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EstadoEntrega {
    private String observaciones;
    private LocalDate fecha;
    private TipoDeEstadoEntrega tipoEstadoEntrega;
}
