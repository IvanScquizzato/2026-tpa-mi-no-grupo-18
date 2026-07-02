package ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega;

import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@ToString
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

    public Entrega(Long id, String direccionEntidad, String razonSocialEntidadBeneficiaria, Double latitud, Double longitud, Boolean fueRecibidoPorLaEntidad, List<Donacion> donacionesAEntregar, List<EstadoEntrega> estadosEntrega) {
        this.id = id;
        this.direccionEntidad = direccionEntidad;
        this.razonSocialEntidadBeneficiaria = razonSocialEntidadBeneficiaria;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fueRecibidoPorLaEntidad = fueRecibidoPorLaEntidad;
        this.donacionesAEntregar = donacionesAEntregar != null ? new ArrayList<>(donacionesAEntregar) : new ArrayList<>();
        this.estadosEntrega = estadosEntrega != null ? new ArrayList<>(estadosEntrega) : new ArrayList<>();
    }


    public void agregarDonacion(Donacion donacion) {
        this.donacionesAEntregar.add(donacion);
    }

    public void agregarEstado(EstadoEntrega estado) {
        this.estadosEntrega.add(estado);
    }
}

