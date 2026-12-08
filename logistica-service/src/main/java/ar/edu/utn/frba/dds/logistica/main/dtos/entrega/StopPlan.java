package ar.edu.utn.frba.dds.logistica.main.dtos.entrega;

import java.time.LocalDateTime;

public record StopPlan(
    Integer stopNumber,
    String deliveryCode,
    LocalDateTime estimatedArrivalTime
) {}
