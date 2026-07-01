package ar.edu.utn.frba.dds.logisticaService.main.dtos.requestApiRutas;

public record Truck(
        String truckId,
        Double weightCapacityKg,
        Double volumeCapacityM3
) {
}
