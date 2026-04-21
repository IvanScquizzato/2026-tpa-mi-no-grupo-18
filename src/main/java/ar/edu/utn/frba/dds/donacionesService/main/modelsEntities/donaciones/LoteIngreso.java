package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.IDonante;
import lombok.AllArgsConstructor;

import java.util.Date;
import java.util.List;

@AllArgsConstructor
public class LoteIngreso {
    private Date fecha;
    private IDonante donante;
    private List<Donacion> donaciones;
}
