package ar.edu.utn.frba.dds.front_end_app.dto.notificaciones;

import java.time.LocalDateTime;

public record NotificacionDto(Long id, String mensaje, LocalDateTime fecha) {
    
}
