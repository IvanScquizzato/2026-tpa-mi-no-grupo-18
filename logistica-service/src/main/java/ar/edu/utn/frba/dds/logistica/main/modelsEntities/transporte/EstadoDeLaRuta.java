package ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte;

import dev.morphia.annotations.Entity;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class EstadoDeLaRuta {
    private LocalDate fecha;
    private TipoDeEstadoRuta tipoDeEstadoRuta;
}
