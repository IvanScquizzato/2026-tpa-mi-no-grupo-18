package ar.edu.utn.frba.dds.logistica.main.dtos.entrega;

import java.time.LocalDateTime;

public record RoutingResult(
    String event_id,
    String event_type,
    String request_id,
    LocalDateTime timestamp,
    RoutingData data
) {}
