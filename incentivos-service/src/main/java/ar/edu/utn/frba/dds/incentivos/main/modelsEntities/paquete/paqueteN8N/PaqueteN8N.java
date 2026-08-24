package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.paqueteN8N;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.IPaquete;
import java.time.LocalDateTime;
import java.util.Map;
import lombok.Getter;

public class PaqueteN8N implements IPaquete {
  public enum EstadoMensaje {
    PENDIENTE, ENVIADO, ERROR
  }
  private EstadoMensaje estado;
  @Getter
  private int cantidadDeIntentos;
  @Getter
  private final Map<String, String> mensajeJson;

  private final LocalDateTime fechaCreacion;

  public PaqueteN8N(Map<String, String> mensajeJson) {
    this.mensajeJson = mensajeJson;
    this.cantidadDeIntentos = 0;
    this.estado = EstadoMensaje.PENDIENTE;
    this.fechaCreacion = LocalDateTime.now();
  }

  @Override
  public LocalDateTime obtenerFecha() {
    return this.fechaCreacion;
  }
  public void marcarComoEnviado(){
    this.estado=EstadoMensaje.ENVIADO;
  }
  public void avisarEnvioFallido(){
    this.cantidadDeIntentos++;
  }
}
