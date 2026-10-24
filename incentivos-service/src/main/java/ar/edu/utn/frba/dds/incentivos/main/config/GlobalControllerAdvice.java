package ar.edu.utn.frba.dds.incentivos.main.config;

import ar.edu.utn.frba.dds.incentivos.main.dtos.ErrorResponse;
import ar.edu.utn.frba.dds.incentivos.main.exceptions.UnauthorizedException;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalControllerAdvice {
  @ExceptionHandler(UnauthorizedException.class)
  public ResponseEntity<ErrorResponse> handleUnauthorized(UnauthorizedException ex){
    return build(HttpStatus.FORBIDDEN, "unathorized", ex.getMessage());
  }
  private ResponseEntity<ErrorResponse> build(HttpStatus status, String error, String message) {
    return ResponseEntity.status(status)
        .body(new ErrorResponse(error, message, Instant.now()));
  }
}
