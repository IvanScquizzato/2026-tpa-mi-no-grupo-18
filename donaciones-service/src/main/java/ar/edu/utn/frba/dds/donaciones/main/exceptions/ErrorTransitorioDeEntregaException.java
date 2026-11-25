package ar.edu.utn.frba.dds.donaciones.main.exceptions;

public class ErrorTransitorioDeEntregaException extends RuntimeException {
  public ErrorTransitorioDeEntregaException(String message) {
    super(message);
  }

  public ErrorTransitorioDeEntregaException(String message, Throwable cause) {
    super(message, cause);
  }
}
