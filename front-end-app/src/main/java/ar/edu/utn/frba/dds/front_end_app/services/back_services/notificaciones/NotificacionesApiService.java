package ar.edu.utn.frba.dds.front_end_app.services.back_services.notificaciones;

import ar.edu.utn.frba.dds.common.messaging.NotificationResponseDto;
import ar.edu.utn.frba.dds.front_end_app.services.internal.WebApiCallerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificacionesApiService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionesApiService.class);
    private final String notificacionesServiceUrl;
    private final WebApiCallerService webApiCaller;

    public NotificacionesApiService(
            @Value("${services.notificaciones.url:${notificaciones.service.url:http://localhost:8082}}") String notificacionesServiceUrl,
            WebApiCallerService webApiCaller) {
        this.notificacionesServiceUrl = notificacionesServiceUrl;
        this.webApiCaller = webApiCaller;
    }

    public List<NotificationResponseDto> obtenerMisNotificaciones(Long idUsuarioAuth) {
        return obtenerMisNotificaciones(idUsuarioAuth, null);
    }

    public List<NotificationResponseDto> obtenerMisNotificaciones(Long idUsuarioAuth, String rol) {
        if (idUsuarioAuth == null) {
            log.warn("Se intentó consultar notificaciones sin idUsuarioAuth");
            return List.of();
        }
        try {
            String url = notificacionesServiceUrl + "/notificaciones/destinatario/" + idUsuarioAuth
                    + (rol != null && !rol.isBlank() ? "?rol=" + rol : "");
            log.info("Consultando notificaciones en {}", url);
            return webApiCaller.getList(url, NotificationResponseDto.class);
        } catch (Exception e) {
            log.error("Error al obtener notificaciones para usuario {}: {}", idUsuarioAuth, e.getMessage());
            return List.of();
        }
    }
}
