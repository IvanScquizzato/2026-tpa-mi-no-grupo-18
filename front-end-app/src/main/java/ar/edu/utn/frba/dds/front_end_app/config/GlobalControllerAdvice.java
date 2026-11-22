package ar.edu.utn.frba.dds.front_end_app.config;

import ar.edu.utn.frba.dds.front_end_app.exceptions.ExpiredTokenException;
import ar.edu.utn.frba.dds.front_end_app.exceptions.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@ControllerAdvice
public class GlobalControllerAdvice {

  private static final Logger log = LoggerFactory.getLogger(GlobalControllerAdvice.class);

  @ModelAttribute("requestURI")
  public String getRequestURI(HttpServletRequest request){
    return request.getRequestURI();
  }
  @ExceptionHandler(ExpiredTokenException.class)
  public String handleExpiredToken(ExpiredTokenException e, HttpServletRequest request){
    log.warn("[Flujo Error 1] [Security] Sesión expirada (ExpiredTokenException) en {} {}: {} -> redirigiendo a /login?expired.",
        request.getMethod(), request.getRequestURI(), e.getMessage());
    return "redirect:/login?expired";
  }
  @ExceptionHandler(UnauthorizedException.class)
  public String handleUnauthorizedException(UnauthorizedException e, HttpServletRequest request){
    log.warn("[Flujo Error 1] [Security] Acceso no autorizado (UnauthorizedException) en {} {}: {} -> redirigiendo a /403.",
        request.getMethod(), request.getRequestURI(), e.getMessage());
    return "redirect:/403";
  }
  @ExceptionHandler(WebClientResponseException.Forbidden.class)
  public String handleUnauthorizedException(WebClientResponseException.Forbidden e, HttpServletRequest request){
    log.warn("[Flujo Error 1] [Security] Backend rechazó solicitud con HTTP 403 Forbidden en {} {}: {} -> redirigiendo a /403.",
        request.getMethod(), request.getRequestURI(), e.getMessage());
    return "redirect:/403";
  }
}
