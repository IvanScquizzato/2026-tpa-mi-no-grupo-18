package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.EstadoDeUnaDonacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.TipoDeEstado;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Periodo;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.hibernate.annotations.SQLJoinTableRestriction;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity @Table(name = "Donaciones")
public class Donacion {
    private Long id;
    private Long idDonante;
    private LocalDate fechaDeCreacion;
    private Subcategoria subcategoria;
    @Getter(lombok.AccessLevel.NONE)
    private List<Bien> bienes = new ArrayList<>();
    private String descripcionGeneral;
    @Getter
    private Necesidad necesidad;
    private Periodo periodo;
    @Getter(lombok.AccessLevel.NONE)
    private List<EstadoDeUnaDonacion> estadosDeDonaciones = new ArrayList<>();

    public void agregarBien(Bien bien) {
        this.bienes.add(bien);
    }

    public String getNombreBien(){return this.bienes.getFirst().getNombre();}

    public List<Bien> getBienes() {
        return this.bienes;
    }

    public void agregarEstado(EstadoDeUnaDonacion estado) {
        this.estadosDeDonaciones.add(estado);
    }

    public List<EstadoDeUnaDonacion> getEstadosDeDonaciones() {
        return this.estadosDeDonaciones;
    }

    public Double getCantidad(){
        return bienes.stream().mapToDouble(Bien::getCantidad).sum();
    }

    public LocalDate fechaUltimoEstado() {
        return this.getEstadosDeDonaciones().getLast().getFecha();
    }

    public Boolean noEstaVencida(){
        return bienes.stream().anyMatch(bien -> bien.noEstaVencido());
    }

    public TipoDeEstado getUltimoEstado(){
        return this.getEstadosDeDonaciones().getLast().getTipo();
    }

     public LocalDate fechaMasProximaDeVencimiento() {
        return this.getBienes().stream()
        .map(Bien::getFechaVencimiento)          // extraemos las fechas
        .filter(Objects::nonNull)                // eiltramos por si alguno es null
        .min(LocalDate::compareTo)               // buscamos la fecha mas proxima
        .orElse(null);                     //si la lista esta vacia, devolvemos null
    }


    public Boolean puedeCambiarDeEstado(TipoDeEstado nuevoEstado){
        return switch (this.getUltimoEstado()){
            case TipoDeEstado.DEPOSITO -> nuevoEstado == TipoDeEstado.VENCIDO || nuevoEstado == TipoDeEstado.ASIGNACION_REALIZADA;
            case TipoDeEstado.ASIGNACION_REALIZADA -> nuevoEstado == TipoDeEstado.LISTA_PARA_ENTREGAR ;
            case TipoDeEstado.LISTA_PARA_ENTREGAR -> nuevoEstado == TipoDeEstado.EN_TRASLADO;
            case TipoDeEstado.EN_TRASLADO -> nuevoEstado == TipoDeEstado.ENTREGADA || nuevoEstado == TipoDeEstado.ENTREGA_FALLIDA; //|| nuevoEstado == TipoDeEstado.LISTA_PARA_ENTREGAR;
            case TipoDeEstado.ENTREGA_FALLIDA -> nuevoEstado == TipoDeEstado.DEPOSITO || nuevoEstado == TipoDeEstado.VENCIDO;
            case TipoDeEstado.ENTREGADA , TipoDeEstado.VENCIDO -> false;
        };
    }

    public void asignarNecesidad(Necesidad necesidad) {
        this.necesidad = necesidad;
        this.periodo = necesidad.getUltimoPeriodo();
        necesidad.agregarDonacion(this);
    }
    public void desasignar(){
        if (this.necesidad != null){
            this.necesidad.desasignar(this);
            this.necesidad = null;
            this.periodo = null;
        }
    }
}
