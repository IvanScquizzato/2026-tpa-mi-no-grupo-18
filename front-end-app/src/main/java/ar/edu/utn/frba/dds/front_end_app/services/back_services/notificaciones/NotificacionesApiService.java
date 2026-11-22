package ar.edu.utn.frba.dds.front_end_app.services.back_services.notificaciones;

import ar.edu.utn.frba.dds.common.messaging.NotificationResponseDto;
import ar.edu.utn.frba.dds.front_end_app.services.internal.WebApiCallerService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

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
        long inicioMs = System.currentTimeMillis();
        try {
            String url = notificacionesServiceUrl + "/notificaciones/destinatario/" + idUsuarioAuth
                    + (rol != null && !rol.isBlank() ? "?rol=" + rol : "");
            log.debug("[Flujo Resiliencia] Consultando notificaciones en {} (usuarioId={}, rol={}).", url, idUsuarioAuth, rol);
            List<NotificationResponseDto> lista = webApiCaller.getList(url, NotificationResponseDto.class);
            log.debug("[Flujo Resiliencia] notificacion-service respondió {} notificación(es) para usuarioId={} en {} ms.",
                    lista != null ? lista.size() : 0, idUsuarioAuth, System.currentTimeMillis() - inicioMs);
            return lista;
        } catch (Exception e) {
            log.warn("[Flujo Resiliencia] notificacion-service no disponible para usuarioId={} ({} ms). Degradación funcional (fallback a lista vacía): {}",
                    idUsuarioAuth, System.currentTimeMillis() - inicioMs, e.getMessage());
            return List.of();
        }
    }
}
