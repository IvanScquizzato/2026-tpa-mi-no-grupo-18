package ar.edu.utn.frba.dds.logisticaService.main.dtos.entrega;

import java.time.LocalDateTime;
import java.util.List;

public record RoutePlan(
    String truckId,
    String assignedRouteId,
    LocalDateTime estimatedStartTime,
    LocalDateTime estimatedEndTime,
    Double totalDistanceKm,
    Integer totalDurationMins,
    List<StopPlan> stops
) {}
