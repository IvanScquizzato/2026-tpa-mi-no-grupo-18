package ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion;

import dev.morphia.annotations.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Ciudad {
    private String nombre;
    private Provincia provincia;
}
