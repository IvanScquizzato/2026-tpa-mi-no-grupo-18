package ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.actores;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MedioDeContacto {
    private String valor;
    private TipoDeContacto tipo;
}
