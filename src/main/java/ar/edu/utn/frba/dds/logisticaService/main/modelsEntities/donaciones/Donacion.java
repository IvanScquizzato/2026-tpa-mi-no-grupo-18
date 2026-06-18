package ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.donaciones;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Donacion {
    private Long id;
    private Long donanteId;
    private String subcategoria;
    private Double cantidad;
    private LocalDate fechaVencimiento;
    private Double pesoKg;
    private Double volumen;
    private Long entidadId;
    private Boolean requierePesaje;
    private Boolean pedirRuta;

    public boolean noEstaVencida() {
        return fechaVencimiento == null || fechaVencimiento.isAfter(LocalDate.now());
    }
}
