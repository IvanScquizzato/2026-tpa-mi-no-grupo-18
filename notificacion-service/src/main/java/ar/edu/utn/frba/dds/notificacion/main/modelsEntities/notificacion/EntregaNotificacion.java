package ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.medioDeContacto.TipoDeContacto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Estado de entrega de una notificación para un contacto concreto.
 * Permite que un reintento no vuelva a enviar al contacto que ya recibió.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "entrega_notificacion",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_entrega_notificacion_contacto",
        columnNames = {"notificacion_id", "contacto"}))
public class EntregaNotificacion {

  public enum EstadoEntrega {
    PENDIENTE, ENVIADA, ERROR
  }

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "notificacion_id", nullable = false)
  private Notificacion notificacion;

  @Column(name = "contacto", nullable = false)
  private String contacto;

  @Enumerated(EnumType.STRING)
  @Column(name = "tipo_contacto")
  private TipoDeContacto tipoContacto;

  @Enumerated(EnumType.STRING)
  @Column(name = "estado", nullable = false)
  private EstadoEntrega estado = EstadoEntrega.PENDIENTE;

  @Column(name = "intentos", nullable = false)
  private int intentos;

  @Column(name = "proximo_intento")
  private LocalDateTime proximoIntento;

  @Column(name = "ultimo_error")
  private String ultimoError;

  public EntregaNotificacion(Notificacion notificacion, String contacto, TipoDeContacto tipoContacto) {
    this.notificacion = notificacion;
    this.contacto = contacto;
    this.tipoContacto = tipoContacto;
    this.estado = EstadoEntrega.PENDIENTE;
  }

  public boolean esEnviada() {
    return estado == EstadoEntrega.ENVIADA;
  }

  public void marcarEnviada() {
    this.estado = EstadoEntrega.ENVIADA;
    this.ultimoError = null;
    this.proximoIntento = null;
  }

  public void registrarFallo(String error, LocalDateTime proximoIntento) {
    this.estado = EstadoEntrega.ERROR;
    this.intentos++;
    this.ultimoError = error;
    this.proximoIntento = proximoIntento;
  }

  public boolean puedeReintentarse(int maxIntentos) {
    if (estado != EstadoEntrega.ERROR || intentos >= maxIntentos) {
      return false;
    }
    return proximoIntento == null || !proximoIntento.isAfter(AppClock.now());
  }
}
