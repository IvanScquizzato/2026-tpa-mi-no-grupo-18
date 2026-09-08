package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.converters.PeriodConverter;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.converters.TipoNecesidadConverter;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import jakarta.persistence.*;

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
    @Id @GeneratedValue( strategy = GenerationType.IDENTITY )
    private Long id;

    @Column(name = "cantidad")
    private Double cantidad;

    @Column(name = "cantidad_donada_total")
    private Double cantidadDonadaTotal = 0.0;

    @Column(name = "fecha_creacion")
    private LocalDate fechaCreacion;

    @ManyToOne( fetch = FetchType.LAZY )
    @JoinColumn( name = "subcategoria_id" )
    private Subcategoria subcategoria;

    @Column( name = "descripcion" )
    private String descripcion;

    @Convert( converter = TipoNecesidadConverter.class )
    @Column( name = "tipo_necesidad" )
    private TipoNecesidad tipoDeNecesidad;

    @Column( name = "unidad_medida")
    private String UnidadDeMedida;

    @Convert( converter = PeriodConverter.class )
    @Column( name = "periodo_correspondiente" )
    private Period periodoCorrespondiente;

    @Column( name = "inicio_recurrencia" )
    private LocalDate inicioRecurrencia;

    @ManyToOne( fetch = FetchType.LAZY)
    @JoinColumn( name = "entidad_beneficiaria_id")
    private EntidadBeneficiaria entidadBeneficiaria;

    @OneToMany(
            mappedBy = "necesidad",
            cascade = CascadeType.REMOVE
    )
    private List<Periodo> historialPeriodos = new ArrayList<>();

    // Se pasaría de Periodo a esta entidad
    // @Column(name="cantidad_donada", columnDefinition = "FLOAT")
    // private Double cantidadDonada;

    // No estaba implementado en el modelo de objetos, pero sí en el modelo de datos
    @OneToOne( fetch = FetchType.LAZY, optional = true )
    @JoinColumn(
            name="donacion_id",
            referencedColumnName = "id"
    )
    private Donacion donacion;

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
