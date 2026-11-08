package ar.edu.utn.frba.dds.common.messaging;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record NotificationResponseDto(
    Long id,
    String mensaje,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime fechaHora
) {
    public String fechaFormateada() {
        return fechaHora != null ? fechaHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "";
    }
}
