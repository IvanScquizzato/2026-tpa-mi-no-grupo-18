package ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.transporte;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EstadoDeLaRuta {
    private LocalDate fecha;
    private TipoDeEstadoRuta tipoDeEstadoRuta;
}
