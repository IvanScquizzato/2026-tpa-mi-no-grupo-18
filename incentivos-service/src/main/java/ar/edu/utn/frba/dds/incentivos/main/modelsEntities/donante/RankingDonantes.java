package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RankingDonantes {
    private List<Donante> ranking;
    private LocalDate fechaRanking;

    @Deprecated
    private YearMonth periodo;

    public int obtenerPosicion(Long idDonante) {
        return ranking.stream().map(Donante::getId).toList().indexOf(idDonante) + 1;
    }
}
