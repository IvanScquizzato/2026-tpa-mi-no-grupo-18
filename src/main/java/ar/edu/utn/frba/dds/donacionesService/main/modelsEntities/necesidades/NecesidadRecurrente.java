package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.necesidades;

import lombok.AllArgsConstructor;

import java.time.Period;

@AllArgsConstructor
public class NecesidadRecurrente extends Necesidad{
    private Number cantidadRecurrente;
    private Period recurrencia;

    public void resetear(){
        this.cantidadAcumulada = 0;
    }
}
