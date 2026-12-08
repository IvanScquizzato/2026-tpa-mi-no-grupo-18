package ar.edu.utn.frba.dds.logistica.main.infrastructure;

import java.time.LocalDate;

public interface DonacionesClient {
    void actualizarEstado(
        Long donacionId,
        String nuevoEstado,
        String motivo,
        String autor,
        LocalDate fecha);
}
