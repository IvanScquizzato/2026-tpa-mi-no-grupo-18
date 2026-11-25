package ar.edu.utn.frba.dds.logistica.main.dtos.outbox;

import java.time.LocalDate;

public record EstadoDonacionPayload(
    Long idDonacion,
    String nuevoEstado,
    String motivo,
    String autor,
    LocalDate fecha
) {}
