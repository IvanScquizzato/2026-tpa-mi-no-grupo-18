package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.paqueteN8N;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.Paquete;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.LocalDateTime;
import java.util.Map;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity @DiscriminatorValue("N8N")
@NoArgsConstructor
public class PaqueteN8N extends Paquete {
  public enum EstadoMensaje {
    PENDIENTE, ENVIADO, ERROR
  }
  @Getter
  @Enumerated(EnumType.STRING)
  @Column(name = "estado_mensaje")
  private EstadoMensaje estado;

  @Getter
  @Column(name = "cantidad_intentos")
  private Integer cantidadDeIntentos;

  @Getter
  @Column(name = "error_configuracion")
  private Boolean errorConfiguracion = false;

  @Getter
  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "mensaje_JSON")
  private Map<String, String> mensajeJson;


  public PaqueteN8N(Map<String, String> mensajeJson) {
    this.mensajeJson = mensajeJson;
    this.cantidadDeIntentos = 0;
    this.estado = EstadoMensaje.PENDIENTE;
    this.fechaDeCreacion = LocalDateTime.now();
  }

  public PaqueteN8N(Map<String, String> mensajeJson, String claveIdempotencia) {
    this(mensajeJson);
    this.claveIdempotencia = claveIdempotencia;
  }

  @Override
  public void marcarComoEnviado(){
    super.marcarComoEnviado();
    this.estado=EstadoMensaje.ENVIADO;
  }

  public void marcarEnviadoConEvidencia(String evidenciaUrl) {
    super.marcarComoEnviado();
    this.estado = EstadoMensaje.ENVIADO;
    this.evidenciaUrl = evidenciaUrl;
    this.ultimoError = null;
  }

  public void marcarError(String error) {
    this.estado = EstadoMensaje.ERROR;
    this.ultimoError = error;
  }

  public void marcarErrorConfiguracion(String error) {
    marcarError(error);
    this.errorConfiguracion = true;
  }

  @Override
  public boolean puedeReintentarse() {
    return !Boolean.TRUE.equals(errorConfiguracion);
  }

  public void avisarEnvioFallido(){
    this.cantidadDeIntentos++;
  }
}
