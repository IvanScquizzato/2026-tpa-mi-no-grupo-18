package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Donacion {
    private LocalDate fecha;
    private Integer cantidadDeBien;
    private String categoria;
    private LocalDate fechaDeRecepcion;
    private Long id;
    private Long idDonante;
    private Boolean fueRecibida;
    private String NombreDeLaEntidadQueRecibe;
}
