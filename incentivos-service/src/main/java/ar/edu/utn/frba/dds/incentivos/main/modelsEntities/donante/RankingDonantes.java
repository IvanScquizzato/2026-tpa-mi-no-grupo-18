package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.util.Comparator;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.hibernate.annotations.EmbeddedColumnNaming;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity @Table(name = "ranking_de_donantes")
public class RankingDonantes {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(mappedBy = "donante", cascade = CascadeType.ALL)
    @JoinColumn(name = "ranking_id", referencedColumnName = "id")
    private List<DonanteEnRanking> ranking;

    @Column(name = "fecha_ranking")
    private LocalDate fechaRanking;

    public RankingDonantes(LocalDate fechaRanking, List<Donante> donantes) {
        this.fechaRanking = fechaRanking;
        this.generarRanking(donantes);
    }

    public YearMonth getPeriodo(){
        return YearMonth.from(this.fechaRanking);
    }
    public int obtenerPosicion(Long idDonante) {
        return ranking.stream().map(d -> d.getDonante().getId()).toList().indexOf(idDonante) + 1;
    }
    public void generarRanking(List<Donante> donantes){
        AtomicInteger index = new AtomicInteger(1);
        this.ranking = donantes.stream()
            .sorted(Comparator.comparingLong(
                (Donante d) -> d.getMisionesCompletadasEnPeriodo(this.getPeriodo())
            ).reversed())
            .map(donante -> new DonanteEnRanking(donante, index.getAndIncrement())).toList();
    }
}
