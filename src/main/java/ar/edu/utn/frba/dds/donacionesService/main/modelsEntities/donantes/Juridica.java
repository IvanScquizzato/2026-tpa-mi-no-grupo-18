package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes;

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
public class Juridica {

  private String razonSocial;
  private TipoPersonaJuridica tipoJuridicia;
  private String rubro;
  private List<Representantes> representantes = new ArrayList<>();

  public void agregarRepresentante(Representantes representante) {
    this.representantes.add(representante);
  }

  public List<Representantes> getRepresentantes() {
    return this.representantes;
  }
}
