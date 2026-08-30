package ar.edu.utn.frba.dds.notificacion.main.modelsEntities.destinatario;

import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.medioDeContacto.MedioDeContacto;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "destinatario")
public class Destinatario {
  public Destinatario(String nombreCompleto, List<MedioDeContacto> mediosDeContactos) {
    this.nombreCompleto = nombreCompleto;
    this.mediosDeContactos = mediosDeContactos;
  }

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nombreCompleto")
  private String nombreCompleto;

  @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  @JoinColumn(name = "destinatario_id", referencedColumnName = "id")
  private List<MedioDeContacto> mediosDeContactos;

  public List<MedioDeContacto> obtenerContactosPreferidos(){
    return this.mediosDeContactos.stream().filter(MedioDeContacto::esPreferido).collect(Collectors.toList());
  }
}
