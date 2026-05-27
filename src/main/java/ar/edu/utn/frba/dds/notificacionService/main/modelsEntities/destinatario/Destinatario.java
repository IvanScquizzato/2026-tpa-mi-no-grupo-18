package ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.destinatario;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.MedioDeContacto;

import java.util.List;
import java.util.stream.Collectors;

public class Destinatario {
  private String nombreCompleto;
  private List<MedioDeContacto> mediosDeContactos;

  public List<MedioDeContacto> obtenerContactosPreferios(){
    return this.mediosDeContactos.stream().filter(medioDeContacto -> medioDeContacto.esPreferido()).collect(Collectors.toList());
  }
}
