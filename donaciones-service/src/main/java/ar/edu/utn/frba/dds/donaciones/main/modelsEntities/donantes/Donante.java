package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.FormularioDeDonacion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
public class Donante {
  @Getter @Setter private Long id;
  @Getter @Setter private Humana datosDePersonaHumana;
  @Getter @Setter private Juridica datosDeEntidadRepresentada;
  @Getter @Setter private FormularioDeDonacion bienesADonar;
  private List<MedioDeContacto> contactos = new ArrayList<>();

  public void agregarContacto(MedioDeContacto contacto) {
    this.contactos.add(contacto);
  }

  public List<MedioDeContacto> getContactos() {
    return this.contactos;
  }

}
