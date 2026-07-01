package ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.Entrega;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Parada {
    private Long id;
    private Integer numeroDeParada;
    private LocalDateTime fechaEntrega;
    private Entrega entrega;
}

