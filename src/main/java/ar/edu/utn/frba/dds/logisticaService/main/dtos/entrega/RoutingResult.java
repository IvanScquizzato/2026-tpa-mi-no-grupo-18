package ar.edu.utn.frba.dds.logisticaService.main.dtos.entrega;

import java.time.LocalDateTime;
import java.util.List;

public record RoutingResult(
    String event_id,
    String event_type,
    String request_id,
    LocalDateTime timestamp,
    RoutingData data
) {}
