package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Donacion {
    private LocalDate fechaDeCreacion;
    private Double cantidadDeBien;
    private String categoria;
    private LocalDate fechaDeRecepcion;
    private Long id;
    private Long idDonante;
    private Boolean fueRecibida;
    private String entidadBeneficiariaId;

    public Donacion(LocalDate fechaDeCreacion, Double cantidadDeBien, String categoria, Long id, Long idDonante, String entidadBeneficiariaId) {
        this.fechaDeCreacion = fechaDeCreacion;
        this.cantidadDeBien = cantidadDeBien;
        this.categoria = categoria;
        this.fechaDeRecepcion = null;
        this.id = id;
        this.idDonante = idDonante;
        this.fueRecibida = false;
        this.entidadBeneficiariaId = entidadBeneficiariaId;
    }

    public void marcarComoRecibida(String entidadQUeLaRecibioId){
        this.fechaDeRecepcion = LocalDate.now();
        this.fueRecibida = true;
        this.entidadBeneficiariaId = entidadQUeLaRecibioId;
    }
}
