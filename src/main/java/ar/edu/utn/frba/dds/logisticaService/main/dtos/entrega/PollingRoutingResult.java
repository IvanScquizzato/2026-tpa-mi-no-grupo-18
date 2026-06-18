package ar.edu.utn.frba.dds.logisticaService.main.dtos.entrega;

import java.time.LocalDateTime;

public record PollingRoutingResult(
        String request_id,
        String status,
        String createdAt,
        String updatedAt,
        RoutingData result,
        RoutingError error
) {
}
