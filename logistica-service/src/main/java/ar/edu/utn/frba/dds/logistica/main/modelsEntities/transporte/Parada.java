package ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.Entrega;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Reference;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
public class Parada {
    private Long id;
    private Integer numeroDeParada;
    private LocalDateTime fechaEntrega;

    @Reference(lazy = true, ignoreMissing = true)
    private Entrega entrega;

    public Boolean estaCompletada(){
        return entrega.fueResuelta();
    }
}
