package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.FormularioDeDonacion;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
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
@Entity
@Table (name="donante")
public class Donante {
  @Id
  @GeneratedValue
  @Getter
  @Setter
  private Long id; //no se le puede poner el @column (name="id_donante") para que el nombre de la columna sea mas expresivo??


// Almacenará "HUMANA" o "JURIDICA" en la base de datos
  @Enumerated(jakarta.persistence.EnumType.STRING)
  @Column(name = "tipoPersona", nullable = false)
  private TipoPersona tipoPersona;


  @Embedded
  @Getter
  @Setter
  private Humana datosDePersonaHumana;

  @Getter
  @Setter
  @Embedded
  private Juridica datosDeEntidadRepresentada;
  @Getter
  @Setter

  private FormularioDeDonacion bienesADonar;
  private List<MedioDeContacto> contactos = new ArrayList<>();

  public void agregarContacto(MedioDeContacto contacto) {
    this.contactos.add(contacto);
  }

  public List<MedioDeContacto> getContactos() {
    return this.contactos;
  }

}
