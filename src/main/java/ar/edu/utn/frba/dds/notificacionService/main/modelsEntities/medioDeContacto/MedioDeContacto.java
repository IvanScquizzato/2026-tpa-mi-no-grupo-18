package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedioDeContacto {
  private String valor;
  private TipoDeContacto tipoDeContacto;
  private boolean esPreferido;

  public boolean esPreferido() {
    return esPreferido;
  }
}
