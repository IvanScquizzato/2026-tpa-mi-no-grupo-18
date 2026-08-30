package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "donante_en_ranking")
public class DonanteEnRanking {
  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "donante_id", referencedColumnName = "id")
  private Donante donante;

  @Column(name = "puesto")
  private Integer puesto;
}
