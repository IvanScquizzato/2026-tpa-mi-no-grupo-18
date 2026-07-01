package ar.edu.utn.frba.dds.logisticaService.main.modelsEntities;

import ar.edu.utn.frba.dds.logisticaService.main.dtos.requestApiRutas.Delivery;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.requestApiRutas.TimeWindow;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.requestApiRutas.Truck;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.requestApiRutas.Warehouse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@AllArgsConstructor
public class PlanificadorRutaRequest {
    @Setter
    String requestId;
    List<DeliveryYDonaciones> deliveriesYDonaciones;
    List<Truck> trucks;
}
