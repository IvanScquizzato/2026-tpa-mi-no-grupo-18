package ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante;

import lombok.Data;

import java.time.YearMonth;
import java.util.List;

@Data
public class RankingDonantes {
    public RankingDonantes(YearMonth periodo, List<Donante> donantes) {
        this.periodo = periodo;
        this.ranking = donantes;
    }

    YearMonth periodo;
    List<Donante> ranking;

    public int obtenerPosicion(Long idDonante) {
        return ranking.stream().map(Donante::getId).toList().indexOf(idDonante) + 1;
    }
}
