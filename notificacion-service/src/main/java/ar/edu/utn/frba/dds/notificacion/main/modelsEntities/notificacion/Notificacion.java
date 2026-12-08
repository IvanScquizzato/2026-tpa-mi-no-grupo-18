package ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.destinatario.Destinatario;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.estadosNotificacion.EstadoNotificacion;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.estadosNotificacion.TipoDeEstado;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.medioDeContacto.TipoDeContacto;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "notificacion",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_notificacion_evento_destinatario",
        columnNames = {"event_id", "destinatario_id"}))
public class Notificacion {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "event_id")
  private UUID eventId;

  @ManyToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  @JoinColumn(name = "destinatario_id", referencedColumnName = "id_destinatario")
  private Destinatario destinatario;

  @Column(name = "mensaje")
  private String mensaje;

  @Embedded
  private PlantillaCanal plantillaCanal;

  @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  @JoinColumn(name = "notificacion_id", referencedColumnName = "id")
  private List<EstadoNotificacion> estadoNotificaciones = new ArrayList<>();

  @OneToMany(mappedBy = "notificacion", cascade = CascadeType.ALL, orphanRemoval = true,
      fetch = FetchType.LAZY)
  private List<EntregaNotificacion> entregas = new ArrayList<>();


  public void registrarEvento(TipoDeEstado tipoEstado) {
    this.estadoNotificaciones.add(new EstadoNotificacion(AppClock.now(), tipoEstado));
  }

  public EstadoNotificacion obtenerUltimoEstado() {
    if (estadoNotificaciones.isEmpty()) return null;
    return estadoNotificaciones.get(estadoNotificaciones.size() - 1);
  }

  public boolean yaFueEnviada() {
    EstadoNotificacion ultimo = obtenerUltimoEstado();
    return ultimo != null && ultimo.getTipo() == TipoDeEstado.ENVIADA;
  }

  public EntregaNotificacion entregaPara(String contacto) {
    if (this.entregas == null) {
      this.entregas = new ArrayList<>();
    }
    return this.entregas.stream()
        .filter(entrega -> entrega.getContacto() != null && entrega.getContacto().equals(contacto))
        .findFirst()
        .orElseGet(() -> {
          EntregaNotificacion nueva = new EntregaNotificacion(this, contacto, null);
          this.entregas.add(nueva);
          return nueva;
        });
  }

  public void registrarEntrega(String contacto, TipoDeContacto tipoContacto, boolean exito, String error,
                               LocalDateTime proximoIntento) {
    EntregaNotificacion entrega = entregaPara(contacto);
    entrega.setTipoContacto(tipoContacto);
    if (exito) {
      entrega.marcarEnviada();
    } else {
      entrega.registrarFallo(error, proximoIntento);
    }
  }
}
