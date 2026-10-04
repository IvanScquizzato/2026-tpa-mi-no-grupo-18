package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.FormularioDeDonacion;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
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
@Table (name="Donantes")
public class Donante {

  @Getter
  @Setter
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_donante")
  private Long id;


// Almacenará "HUMANA" o "JURIDICA" en la base de datos. Queda pendiente argregar la logica para que se complete
  @Getter
  @Setter
  @Enumerated(jakarta.persistence.EnumType.STRING)
  @Column(name = "tipoPersona")
  private TipoPersona tipoPersona;

  @Getter
  @Setter
  @Column(name = "id_usuario_auth")
  private Long idUsuarioAuth;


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

// El valor "donante" hace referencia explícita al nombre del atributo en la clase FormularioDeDonacion
  @OneToOne(mappedBy = "donante", cascade = CascadeType.ALL) //uso mapped by para resolver la bidireccionalidad uno a uno, el FK va a estar en FormularioDeDonacion
  private FormularioDeDonacion bienesADonar;

  /**
  acá hay un problema: el donante deberia tener muchos formularios de donacion, porque deberia poder donar muchos donaciones en cada uno
  Entonces, si la relacion es uno a uno, hay que cambiar como se mapea la entidad en FormularioDeDonacion
    si la relacion es uno a muchos, hay que cambiar aca la logica porque deberia ser una Lista de formularios de donacion
*/
  @OneToMany(cascade = CascadeType.ALL)
  @JoinColumn(name="id_titularDonante", referencedColumnName="id_donante")
  private List<MedioDeContacto> contactos = new ArrayList<>();

  public Donante(TipoPersona tipoPersona, Humana datosDePersonaHumana, Juridica datosDeEntidadRepresentada, FormularioDeDonacion bienesADonar, List<MedioDeContacto> contactos) {
    this.tipoPersona = tipoPersona;
    this.datosDePersonaHumana = datosDePersonaHumana;
    this.datosDeEntidadRepresentada = datosDeEntidadRepresentada;
    this.bienesADonar = bienesADonar;
    this.contactos = contactos;
  }


  public void agregarContacto(MedioDeContacto contacto) {
    this.contactos.add(contacto);
  }

  public List<MedioDeContacto> getContactos() {
    return this.contactos;
  }

}
