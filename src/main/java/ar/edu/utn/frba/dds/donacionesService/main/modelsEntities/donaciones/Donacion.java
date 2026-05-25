package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.estadoDonaciones.EstadoDeUnaDonacion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.necesidades.Necesidad;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Donacion {
    private Long id;
    private Long idDonante;
    private LocalDate fechaDeCreacion;
    @Getter(lombok.AccessLevel.NONE)
    private List<Bien> bienes = new ArrayList<>();
    private String subcategoria;
    private String descripcionGeneral;
    @Getter(lombok.AccessLevel.NONE)
    private List<EstadoDeUnaDonacion> estadosDeDonaciones = new ArrayList<>();

    public void agregarBien(Bien bien) {
        this.bienes.add(bien);
    }

    public List<Bien> getBienes() {
        return this.bienes;
    }

    public void agregarEstado(EstadoDeUnaDonacion estado) {
        this.estadosDeDonaciones.add(estado);
    }

    public List<EstadoDeUnaDonacion> getEstadosDeDonaciones() {
        return this.estadosDeDonaciones;
    }

    public Integer getCantidad(){
        return bienes.stream().mapToInt(bien->bien.getCantidad()).sum();
    }
    public LocalDate fechaUltimoEstado() {
        return this.getEstadosDeDonaciones().getLast().getFecha();
    }

    public Boolean noEstaVencida(){
        return bienes.stream().anyMatch(bien -> bien.noEstaVencido());
    }
}
