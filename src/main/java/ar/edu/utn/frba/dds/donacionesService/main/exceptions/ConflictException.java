package ar.edu.utn.frba.dds.donacionesService.main.exceptions;

public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
