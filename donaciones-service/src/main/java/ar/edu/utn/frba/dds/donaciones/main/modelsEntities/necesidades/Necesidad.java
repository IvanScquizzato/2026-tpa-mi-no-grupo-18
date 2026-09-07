package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity @Table(name = "Necesidades")
public class Necesidad {
    private Long id;
    private Double cantidad;
    private Double cantidadDonadaTotal = 0.0;
    private LocalDate fechaCreacion;
    private Subcategoria subcategoria;
    private String descripcion;
    private TipoNecesidad tipoDeNecesidad;
    private String UnidadDeMedida;
    private Period periodoCorrespondiente;
    private LocalDate inicioRecurrencia;
    private EntidadBeneficiaria entidadBeneficiaria;
    private List<Periodo> historialPeriodos = new ArrayList<>();

    public List<Donacion> getDonacionesUltimoTrimestreDeEntidad(){
        return entidadBeneficiaria.ultimasDonacionesDelTrimestre();
    }
    private void aumentarCantidad(Double cantidad){
        this.tipoDeNecesidad.aumentarCantidad(this, cantidad, this.historialPeriodos);
    }

    public Double getCantidadDonada(){
        return this.tipoDeNecesidad.getCantidadDonada(this, this.historialPeriodos);
    }
    public TipoNecesidadEnum getTipoNecesidad(){
        return this.tipoDeNecesidad.getTipoNecesidad();
    }

    public Periodo getUltimoPeriodo(){
        return this.tipoDeNecesidad.getUltimoPeriodo(this, this.historialPeriodos);
    }
    public void agregarDonacion(Donacion donacion){
        this.entidadBeneficiaria.agregarDonacion(donacion);
        this.aumentarCantidad(donacion.getCantidad());
    }
    public void desasignar(Donacion donacion){
        this.entidadBeneficiaria.removerDonacion(donacion);
        this.tipoDeNecesidad.desasignar(donacion);
    }

    public List<Periodo> getHistorialPeriodos() {
        this.tipoDeNecesidad.actualizarPeriodos(this, this.historialPeriodos);
        return this.historialPeriodos;
    }
}
