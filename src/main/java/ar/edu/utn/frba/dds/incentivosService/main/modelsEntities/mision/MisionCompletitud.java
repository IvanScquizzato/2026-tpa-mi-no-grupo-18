package ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.mision;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Insignia;

import java.util.HashSet;

public class MisionCompletitud extends Mision{
    Double cantidadDonacionesDistintas;

    public MisionCompletitud(Insignia insignia, Double cantidadDonacionesDistintas) {
        super(insignia);
        this.cantidadDonacionesDistintas = cantidadDonacionesDistintas;
    }

    @Override
    public Double progreso() {
        return new HashSet<>(this.donacionesParaEstaMision.stream().map(d -> d.getCategoria().getNombre()).toList()).size() * 100/cantidadDonacionesDistintas;
    }
}
