package ar.edu.utn.frba.dds.logistica.main.controllers.advice;


import ar.edu.utn.frba.dds.logistica.main.exception.EstructuraInesperadaException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExeptionHandler {
    @ExceptionHandler(EstructuraInesperadaException.class)
    public ResponseEntity<String> handleEstructuraInesperada(EstructuraInesperadaException ex) {
        ex.printStackTrace(System.err);
        return ResponseEntity.ok("Error recibido");
    }
}

