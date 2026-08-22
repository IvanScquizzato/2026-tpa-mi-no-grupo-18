package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.difusion;

import ar.edu.utn.frba.dds.incentivos.main.infrastructure.difusionInsignias.DifusionAdapter;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Getter
public class MensajeDifusion {
  public enum EstadoMensaje {
    NUEVO, PENDIENTE, ENVIADO, ERROR
  }

  private EstadoMensaje estado;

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
  public void difundir(DifusionAdapter difusor){
    try {
      System.out.println("Enviando insignia: " + this.getNombreInsignia() + " a n8n.");

      difusor.difundir(this);

      this.estado = EstadoMensaje.ENVIADO;
      System.out.println("Mensaje enviado exitosamente a n8n.");
    } catch (Exception e) {
      // Si falla sumamos un intento y seteamos su estado en PENDIENTE
      this.cantidadDeIntentos++;
      this.estado = EstadoMensaje.PENDIENTE;
      System.out.println("Error al enviar el mensaje. Intento número: " + this.getCantidadDeIntentos());
      System.out.println("Motivo del error: " + e.getMessage());
    }
  }
}
