package ar.edu.utn.frba.dds.donaciones.main.controllers.advice;

import ar.edu.utn.frba.dds.common.exceptions.BusinessException;
import ar.edu.utn.frba.dds.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.donaciones.main.dtos.error.ErrorResponse;
import ar.edu.utn.frba.dds.donaciones.main.exceptions.ConflictException;
import ar.edu.utn.frba.dds.donaciones.main.exceptions.UnauthorizedException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        log.warn("[Flujo Error 2] Recurso no encontrado en donaciones-service (HTTP 404): {}", ex.getMessage());
        return build(HttpStatus.NOT_FOUND, "not_found", ex.getMessage());
    }

    @ExceptionHandler({BusinessException.class, IllegalArgumentException.class})
    public ResponseEntity<ErrorResponse> handleBadRequest(RuntimeException ex) {
        log.warn("[Flujo Error 2] Validación o regla de negocio rechazada en donaciones-service (HTTP 400, {}): {}",
                ex.getClass().getSimpleName(), ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, "bad_request", ex.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflict(ConflictException ex) {
        log.warn("[Flujo Error 2] Conflicto de estado/datos en donaciones-service (HTTP 409): {}", ex.getMessage());
        return build(HttpStatus.CONFLICT, "conflict", ex.getMessage());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorized(UnauthorizedException ex){
        log.warn("[Flujo Error 1] [Security] UnauthorizedException en donaciones-service (HTTP 403): {}", ex.getMessage());
        return build(HttpStatus.FORBIDDEN, "unathorized", ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        log.error("[donaciones-service] Error interno inesperado (HTTP 500): {}", ex.getMessage(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "internal_error", ex.getMessage() != null ? ex.getMessage() : "Ocurrió un error interno");
    }
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> handleAccessDeniedException(AccessDeniedException ex) {
        Map<String, String> errorResponse = new HashMap<>();

        errorResponse.put("mensaje", ex.getMessage());
        errorResponse.put("status", "403");
        log.warn("[Flujo Error 1] [Security] Acceso denegado en donaciones-service (HTTP 403): {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String error, String message) {
        return ResponseEntity.status(status)
            .body(new ErrorResponse(error, message, Instant.now()));
    }
}
