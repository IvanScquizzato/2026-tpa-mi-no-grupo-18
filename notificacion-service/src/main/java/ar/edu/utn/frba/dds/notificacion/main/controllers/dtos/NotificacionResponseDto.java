package ar.edu.utn.frba.dds.notificacion.main.controllers.dtos;

import java.time.LocalDateTime;

public record NotificacionResponseDto(
    Long id,
    String mensaje,
    LocalDateTime fecha
) {
}
