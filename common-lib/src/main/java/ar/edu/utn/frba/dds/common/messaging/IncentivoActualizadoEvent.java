package ar.edu.utn.frba.dds.common.messaging;

import java.time.LocalDateTime;

/**
 * Señal de que el estado de incentivos de una persona donante cambió (progreso, misión,
 * insignia o categoría). No transporta el estado completo: la vista de Incentivos refresca
 * su fragmento SSR al recibirlo.
 *
 * <p>{@code idUsuarioAuth} es la identidad de autenticación que se usa como
 * {@code Principal} del WebSocket para entregar el evento solo a la sesión correcta.</p>
 */
public record IncentivoActualizadoEvent(
    Long idUsuarioAuth,
    Long idDonanteDonacionesService,
    String motivo,
    LocalDateTime fecha
) {
}
