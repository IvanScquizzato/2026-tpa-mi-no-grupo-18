package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.destinatario;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.MedioDeContacto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Destinatario {
  private String nombreCompleto;
  private List<MedioDeContacto> mediosDeContactos;

  public List<MedioDeContacto> obtenerContactosPreferidos(){
    return this.mediosDeContactos.stream().filter(MedioDeContacto::esPreferido).collect(Collectors.toList());
  }
}
