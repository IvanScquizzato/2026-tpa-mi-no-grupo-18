package ar.edu.utn.frba.dds.front_end_app.controllers;

import ar.edu.utn.frba.dds.common.messaging.NotificationResponseDto;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.notificaciones.NotificacionesApiService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionesRestController {

    private final NotificacionesApiService notificacionesApiService;

    public NotificacionesRestController(NotificacionesApiService notificacionesApiService) {
        this.notificacionesApiService = notificacionesApiService;
    }

    @GetMapping
    public List<NotificationResponseDto> obtenerMisNotificaciones(HttpSession session, org.springframework.security.core.Authentication authentication) {
        Object idUsuarioObj = session.getAttribute("idUsuarioAuth");
        if (idUsuarioObj == null) {
            return List.of();
        }
        try {
            Long idUsuarioAuth = Long.parseLong(idUsuarioObj.toString());
            boolean esAdmin = authentication != null && authentication.getAuthorities() != null
                    && authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority() != null && a.getAuthority().toUpperCase().contains("ADMINISTRADOR"));
            return notificacionesApiService.obtenerMisNotificaciones(idUsuarioAuth, esAdmin ? "ADMINISTRADOR" : null);
        } catch (NumberFormatException e) {
            return List.of();
        }
    }
}
