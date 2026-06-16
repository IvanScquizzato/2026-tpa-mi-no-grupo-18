package ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.ubicacion;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Direccion {
    private String calle;
    private int altura;
    private Ciudad ciudad;
    private Double latitud;
    private Double longitud;
}
