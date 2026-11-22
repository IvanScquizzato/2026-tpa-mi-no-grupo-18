package ar.edu.utn.frba.dds.logistica.main.controllers.advice;

import ar.edu.utn.frba.dds.logistica.main.dtos.ErrorResponse;
import ar.edu.utn.frba.dds.logistica.main.exception.EstructuraInesperadaException;
import ar.edu.utn.frba.dds.logistica.main.exception.UnauthorizedException;
import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@RestControllerAdvice
public class GlobalExeptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> handleResponseStatus(ResponseStatusException ex) {
        log.warn("[Flujo Error 2] ResponseStatusException en logistica-service (HTTP {}): {}",
                ex.getStatusCode().value(), ex.getReason());
        return ResponseEntity.status(ex.getStatusCode()).body(ex.getReason());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleIllegalState(IllegalStateException ex) {
        log.warn("[Flujo Error 2] Estado inválido en logistica-service (HTTP 400): {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(EstructuraInesperadaException.class)
    public ResponseEntity<String> handleEstructuraInesperada(EstructuraInesperadaException ex) {
        log.error("[logistica-service] Estructura inesperada recibida: {}", ex.getMessage(), ex);
        return ResponseEntity.ok("Error recibido");
    }
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorized(UnauthorizedException ex){
        log.warn("[Flujo Error 1] [Security] UnauthorizedException en logistica-service (HTTP 403): {}", ex.getMessage());
        return build(HttpStatus.FORBIDDEN, "unathorized", ex.getMessage());
    }
    private ResponseEntity<ErrorResponse> build(HttpStatus status, String error, String message) {
        return ResponseEntity.status(status)
            .body(new ErrorResponse(error, message, Instant.now()));
    }
}
