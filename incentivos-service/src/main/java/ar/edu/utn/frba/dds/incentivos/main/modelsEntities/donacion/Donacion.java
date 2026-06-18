package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Subcategoria;
import lombok.Data;
import lombok.Getter;

import java.time.LocalDate;

@Data
public class Donacion {
    Long id;
    Long idDonante;
    LocalDate fecha;
    Integer cantidadDeBien;
    Subcategoria subcategoria;
    Boolean fueRecibida;
    EntidadBeneficiaria entidadBeneficiaria;

    public Categoria getCategoria(){
        return subcategoria.getCategoria();
    }
}
