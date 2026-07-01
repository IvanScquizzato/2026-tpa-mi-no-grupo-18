package ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Entrega {
    private Long id;
    private String direccionEntidad;
    private String razonSocialEntidadBeneficiaria;
    private Double latitud;
    private Double longitud;
    private Boolean fueRecibidoPorLaEntidad;

    @Setter(AccessLevel.NONE)
    private List<Donacion> donacionesAEntregar = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    private List<EstadoEntrega> estadosEntrega = new ArrayList<>();

    public void agregarDonacion(Donacion donacion) {
        this.donacionesAEntregar.add(donacion);
    }

    public void agregarEstado(EstadoEntrega estado) {
        this.estadosEntrega.add(estado);
    }
}
