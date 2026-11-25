package ar.edu.utn.frba.dds.front_end_app.config;

import ar.edu.utn.frba.dds.front_end_app.exceptions.BackendNoDisponibleException;
import ar.edu.utn.frba.dds.front_end_app.exceptions.ExpiredTokenException;
import ar.edu.utn.frba.dds.front_end_app.exceptions.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalControllerAdvice {

  private static final Logger log = LoggerFactory.getLogger(GlobalControllerAdvice.class);

  private static final String VISTA_ERROR_SERVIDOR = "error/500";
  private static final String TITULO_SERVICIO_NO_DISPONIBLE = "Servicio no disponible";
  private static final String MENSAJE_SERVICIO_NO_DISPONIBLE =
      "Uno de nuestros servicios no está disponible en este momento. Por favor, intentá nuevamente en unos minutos.";
  private static final String TITULO_ERROR_SERVIDOR = "Error del servidor";
  private static final String MENSAJE_ERROR_SERVIDOR =
      "Ocurrió un error inesperado al procesar tu solicitud. Por favor, intentá nuevamente en unos minutos.";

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

  /**
   * Un microservicio no respondió (caído, timeout, conexión rechazada).
   */
  @ExceptionHandler(BackendNoDisponibleException.class)
  public ModelAndView handleBackendNoDisponible(BackendNoDisponibleException e, HttpServletRequest request,
                                                HttpServletResponse response, HandlerMethod handler) throws IOException {
    return manejarErrorServidor(e, request, response, handler, HttpStatus.SERVICE_UNAVAILABLE,
        TITULO_SERVICIO_NO_DISPONIBLE, MENSAJE_SERVICIO_NO_DISPONIBLE);
  }

  /**
   * WebClient no pudo conectarse con el microservicio.
   */
  @ExceptionHandler(WebClientRequestException.class)
  public ModelAndView handleWebClientRequest(WebClientRequestException e, HttpServletRequest request,
                                             HttpServletResponse response, HandlerMethod handler) throws IOException {
    return manejarErrorServidor(e, request, response, handler, HttpStatus.SERVICE_UNAVAILABLE,
        TITULO_SERVICIO_NO_DISPONIBLE, MENSAJE_SERVICIO_NO_DISPONIBLE);
  }

  /**
   * El microservicio respondió con un error. Los 5xx se informan como error del servidor;
   * el resto cae en el manejo genérico.
   */
  @ExceptionHandler(WebClientResponseException.class)
  public ModelAndView handleWebClientResponse(WebClientResponseException e, HttpServletRequest request,
                                              HttpServletResponse response, HandlerMethod handler) throws IOException {
    HttpStatus status = e.getStatusCode().is5xxServerError() ? HttpStatus.BAD_GATEWAY : HttpStatus.INTERNAL_SERVER_ERROR;
    return manejarErrorServidor(e, request, response, handler, status,
        TITULO_ERROR_SERVIDOR, MENSAJE_ERROR_SERVIDOR);
  }

  /**
   * Último recurso para cualquier error no contemplado.
   * Las excepciones de seguridad y las propias de Spring MVC (404, 405, 400, etc.)
   * se relanzan para que las sigan manejando Spring Security y Spring MVC.
   */
  @ExceptionHandler(Exception.class)
  public ModelAndView handleException(Exception e, HttpServletRequest request,
                                      HttpServletResponse response, HandlerMethod handler) throws Exception {
    if (e instanceof AccessDeniedException || e instanceof AuthenticationException || e instanceof ErrorResponse) {
      throw e;
    }
    return manejarErrorServidor(e, request, response, handler, HttpStatus.INTERNAL_SERVER_ERROR,
        TITULO_ERROR_SERVIDOR, MENSAJE_ERROR_SERVIDOR);
  }

  private ModelAndView manejarErrorServidor(Exception e, HttpServletRequest request, HttpServletResponse response,
                                            HandlerMethod handler, HttpStatus status,
                                            String titulo, String mensaje) throws IOException {
    // Si en la cadena de causas hay un problema de sesión o permisos, se mantiene el comportamiento de seguridad.
    for (Throwable causa = e; causa != null; causa = causa.getCause()) {
      if (causa instanceof ExpiredTokenException) {
        log.warn("[Flujo Error 1] [Security] Sesión expirada detectada como causa de error en {} {}: {} -> redirigiendo a /login?expired.",
            request.getMethod(), request.getRequestURI(), causa.getMessage());
        return esRespuestaJson(handler)
            ? escribirJson(response, HttpStatus.UNAUTHORIZED, "La sesión expiró")
            : new ModelAndView("redirect:/login?expired");
      }
      if (causa instanceof UnauthorizedException || causa instanceof WebClientResponseException.Forbidden) {
        log.warn("[Flujo Error 1] [Security] Acceso no autorizado detectado como causa de error en {} {}: {} -> redirigiendo a /403.",
            request.getMethod(), request.getRequestURI(), causa.getMessage());
        return esRespuestaJson(handler)
            ? escribirJson(response, HttpStatus.FORBIDDEN, "Acceso denegado")
            : new ModelAndView("redirect:/403");
      }
    }

    log.error("[Flujo Error] Error del servidor (HTTP {}) en {} {}: {}",
        status.value(), request.getMethod(), request.getRequestURI(), e.getMessage(), e);

    // Los endpoints que devuelven ResponseEntity / @ResponseBody informan el error en la misma página: no se devuelve HTML.
    if (esRespuestaJson(handler)) {
      return escribirJson(response, status, mensaje);
    }

    ModelAndView mav = new ModelAndView(VISTA_ERROR_SERVIDOR);
    mav.setStatus(status);
    mav.addObject("titulo", titulo);
    mav.addObject("tituloError", titulo);
    mav.addObject("mensajeError", mensaje);
    return mav;
  }

  private boolean esRespuestaJson(HandlerMethod handler) {
    if (handler == null) {
      return false;
    }
    return HttpEntity.class.isAssignableFrom(handler.getReturnType().getParameterType())
        || handler.hasMethodAnnotation(ResponseBody.class)
        || AnnotatedElementUtils.hasAnnotation(handler.getBeanType(), ResponseBody.class);
  }

  private ModelAndView escribirJson(HttpServletResponse response, HttpStatus status, String mensaje) throws IOException {
    response.setStatus(status.value());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setCharacterEncoding("UTF-8");
    response.getWriter().write("{\"error\":\"" + mensaje + "\"}");
    return null;
  }
}
