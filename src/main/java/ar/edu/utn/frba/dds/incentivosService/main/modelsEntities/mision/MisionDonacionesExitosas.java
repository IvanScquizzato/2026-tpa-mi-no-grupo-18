package ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.mision;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Insignia;

public class MisionDonacionesExitosas extends Mision{
    Double donacionesRecibidas;

    public MisionDonacionesExitosas(Insignia insignia, Double donacionesRecibidas) {
        super(insignia);
        this.donacionesRecibidas = donacionesRecibidas;
    }

    @Override
    public Double progreso() {
        return this.donacionesParaEstaMision.stream().filter(Donacion::getFueRecibida).count() *100/donacionesRecibidas;
    }
}
