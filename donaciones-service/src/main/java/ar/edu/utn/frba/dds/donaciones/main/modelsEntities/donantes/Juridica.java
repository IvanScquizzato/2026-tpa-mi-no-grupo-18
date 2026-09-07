package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class Juridica {

  @Column(name="razonSocial")
  private String razonSocial;

  @Embedded
  private TipoPersonaJuridica tipoJuridica;

  @Column(name="rubro")
  private String rubro;

  @OneToMany(cascade = CascadeType.ALL)
  @JoinColumn(name="id_donantePersonaJuridicaRepresentado", referencedColumnName="id_donante")
  private List<Representante> representantes = new ArrayList<>();

  public void agregarRepresentante(Representante representante) {
    this.representantes.add(representante);
  }

  public List<Representante> getRepresentantes() {
    return this.representantes;
  }
}
