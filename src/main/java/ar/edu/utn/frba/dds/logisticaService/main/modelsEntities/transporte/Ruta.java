package ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.transporte;

import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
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
