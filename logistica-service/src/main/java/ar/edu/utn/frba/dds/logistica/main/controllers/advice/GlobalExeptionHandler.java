package ar.edu.utn.frba.dds.logistica.main.controllers.advice;

import ar.edu.utn.frba.dds.logistica.main.exception.EstructuraInesperadaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExeptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> handleResponseStatus(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).body(ex.getReason());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleIllegalState(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(EstructuraInesperadaException.class)
    public ResponseEntity<String> handleEstructuraInesperada(EstructuraInesperadaException ex) {
        ex.printStackTrace(System.err);
        return ResponseEntity.ok("Error recibido");
    }
}
