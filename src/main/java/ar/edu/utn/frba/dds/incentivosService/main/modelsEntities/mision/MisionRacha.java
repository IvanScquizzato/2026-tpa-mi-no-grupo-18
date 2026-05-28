package ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.mision;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Insignia;
import lombok.Setter;

import java.time.LocalDate;
import java.time.YearMonth;

public class MisionRacha extends Mision{
    @Setter
    Double mesesConsecutivos;

    public MisionRacha(Insignia insignia, Double mesesConsecutivos) {
        super(insignia);
        this.mesesConsecutivos = mesesConsecutivos;
    }

    @Override
    public Double progreso(){
        if (this.donacionesParaEstaMision.isEmpty()) return 0.0;
        int maxRacha = 1;
        int rachaActual = 1;

        YearMonth ultimoMes = YearMonth.from(this.donacionesParaEstaMision.getFirst().getFecha());

        for (int i = 1; i < this.donacionesParaEstaMision.size(); i++) {
            YearMonth mesActual = YearMonth.from(this.donacionesParaEstaMision.get(i).getFecha());


            if (ultimoMes.plusMonths(1).equals(mesActual)) {
                rachaActual++;
                ultimoMes = mesActual;
            }

            else if (mesActual.isAfter(ultimoMes.plusMonths(1))) {
                rachaActual = 1;
                ultimoMes = mesActual;
            }

            if (rachaActual > maxRacha) {
                maxRacha = rachaActual;
            }
        }
        return  maxRacha * 100 / mesesConsecutivos;
    }
}
