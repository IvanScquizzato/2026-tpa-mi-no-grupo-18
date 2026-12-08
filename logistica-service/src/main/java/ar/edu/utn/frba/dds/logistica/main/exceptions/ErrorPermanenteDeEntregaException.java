package ar.edu.utn.frba.dds.logistica.main.exceptions;

public class ErrorPermanenteDeEntregaException extends RuntimeException {
  public ErrorPermanenteDeEntregaException(String message) {
    super(message);
  }

  public ErrorPermanenteDeEntregaException(String message, Throwable cause) {
    super(message, cause);
  }
}
