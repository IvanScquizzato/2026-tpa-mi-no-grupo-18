package ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.transporte;

import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.entrega.Entrega;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Parada {
    private Long id;
    private Integer numeroDeParada;
    private LocalDateTime fechaEntrega;
    private Entrega entrega;
}
