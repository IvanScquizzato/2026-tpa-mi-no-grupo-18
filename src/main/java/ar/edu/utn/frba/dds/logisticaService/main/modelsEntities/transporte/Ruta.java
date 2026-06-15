package ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.transporte;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Ruta {
    private Long id;
    private Double distanciaARecorrer;
    private LocalDateTime fechaDeComienzoDeViaje;
    private LocalDateTime fechaFinDeViaje;

    @Setter(AccessLevel.NONE)
    private List<Parada> paradas = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    private List<EstadoDeLaRuta> estadosDeLaRuta = new ArrayList<>();

    public void agregarParada(Parada parada) {
        this.paradas.add(parada);
    }

    public void agregarEstado(EstadoDeLaRuta estado) {
        this.estadosDeLaRuta.add(estado);
    }
}
