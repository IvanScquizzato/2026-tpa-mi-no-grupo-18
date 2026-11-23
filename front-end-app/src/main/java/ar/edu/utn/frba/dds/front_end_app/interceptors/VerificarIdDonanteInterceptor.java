package ar.edu.utn.frba.dds.front_end_app.interceptors;

import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.DonanteApiService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class VerificarIdDonanteInterceptor implements HandlerInterceptor {
  private static final Logger log = LoggerFactory.getLogger(VerificarIdDonanteInterceptor.class);
  private final DonanteApiService donanteApiService;

  public VerificarIdDonanteInterceptor(DonanteApiService donanteApiService) {
    this.donanteApiService = donanteApiService;
  }

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception{
    HttpSession session = request.getSession();

    Object donanteId = session.getAttribute("idDonante");
    if (donanteId == null && session.getAttribute("idUsuarioAuth") != null) {
      try {
        Long usuarioId = Long.parseLong(session.getAttribute("idUsuarioAuth").toString());
        log.debug("[Flujo 1] Resolviendo idDonante en sesión para idUsuarioAuth={} en ruta '{}'.",
            usuarioId, request.getRequestURI());
        var donanteDto = donanteApiService.obtenerPorIdUsuarioAuth(usuarioId);
        Long donId = donanteDto != null ? donanteDto.id() : null;
        if (donId != null) {
          session.setAttribute("idDonante", donId);
          log.info("[Flujo 1] Primer acceso de Persona Donante: idDonante={} vinculado en sesión para idUsuarioAuth={}.",
              donId, usuarioId);
        } else {
          log.warn("[Flujo 1] No se pudo vincular idDonante en sesión para idUsuarioAuth={} (donaciones-service devolvió null).",
              usuarioId);
        }
      } catch (Exception e) {
        // En caso de que no tenga entidad asociada aún
        log.warn("[Flujo 1] No se pudo obtener idDonante para idUsuarioAuth={} al acceder a '{}': {}",
            session.getAttribute("idUsuarioAuth"), request.getRequestURI(), e.getMessage());
      }
    }
    return true;
  }
}
