package ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.ubicacion;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Ciudad {
    private String nombre;
    private Provincia provincia;
}
