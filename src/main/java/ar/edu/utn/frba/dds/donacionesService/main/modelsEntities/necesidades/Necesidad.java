package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.necesidades;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.categorias.Subcategoria;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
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
public class Necesidad {
    private Long id;
    private Double cantidad;
    private Double cantidadDonada = 0.0;
    private LocalDate fechaCreacion;
    private Subcategoria subcategoria;
    private String descripcion;
    private TipoDeNecesidad tipoDeNecesidad;
    private String UnidadDeMedida;
    private Period periodoCorrespondiente;
    private EntidadBeneficiaria entidadBeneficiaria;

    public List<Donacion> getDonacionesUltimoTrimestreDeEntidad(){
        return entidadBeneficiaria.ultimasDonacionesDelTrimestre();
    }
    public void aumentarCantidad(Double cantidad){
        this.cantidadDonada +=cantidad;
    }
}
