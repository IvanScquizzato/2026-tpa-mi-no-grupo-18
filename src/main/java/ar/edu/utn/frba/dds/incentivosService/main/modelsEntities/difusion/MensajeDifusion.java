package ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.difusion;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
public class MensajeDifusion {
  public enum EstadoMensaje {
    NUEVO, PENDIENTE, ENVIADO, ERROR
  }

  @Setter
  private EstadoMensaje estado;

  @Setter
  private int cantidadDeIntentos;

  private String nombreUsuario;
  private String nombreInsignia;
  private String tipoMision;

  public MensajeDifusion(String nombreUsuario, String nombreInsignia, String tipoMision) {
    this.nombreUsuario = nombreUsuario;
    this.nombreInsignia = nombreInsignia;
    this.tipoMision = tipoMision;
    this.estado = EstadoMensaje.NUEVO;
    this.cantidadDeIntentos = 0;
  }
}
