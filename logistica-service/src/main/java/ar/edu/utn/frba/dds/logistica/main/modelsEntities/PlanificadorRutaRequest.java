package ar.edu.utn.frba.dds.logistica.main.modelsEntities;

import ar.edu.utn.frba.dds.logistica.main.dtos.requestApiRutas.Truck;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity("planificadorRutaRequests")
public class PlanificadorRutaRequest {
    @Setter
    @Id
    String requestId;
    List<DeliveryYDonaciones> deliveriesYDonaciones;
    List<Truck> trucks;
}
