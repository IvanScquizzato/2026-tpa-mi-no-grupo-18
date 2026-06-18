package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision;


import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Insignia;

import java.util.Comparator;

public class MisionHabilDonador extends Mision{
    Double cantidadDeBienesEnDonacion;

    public MisionHabilDonador(Insignia insignia, Double cantidadDeBienesEnDonacion) {
        super(insignia);
        this.cantidadDeBienesEnDonacion = cantidadDeBienesEnDonacion;
    }

    @Override
    public Double progreso() {
        return this.donacionesParaEstaMision.stream()
                .map(Donacion::getCantidadDeBien).
                max(Comparator.naturalOrder()).
                orElse(0) * 100 /cantidadDeBienesEnDonacion;
    }
}
