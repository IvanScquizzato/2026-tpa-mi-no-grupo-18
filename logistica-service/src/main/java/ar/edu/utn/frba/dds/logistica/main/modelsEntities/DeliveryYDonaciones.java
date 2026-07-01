package ar.edu.utn.frba.dds.logisticaService.main.modelsEntities;

import ar.edu.utn.frba.dds.logisticaService.main.dtos.requestApiRutas.Delivery;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.donaciones.Donacion;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.service.annotation.GetExchange;

import java.util.List;
@Getter
@AllArgsConstructor
@Setter
public class DeliveryYDonaciones {
    Delivery delivery;
    List<Donacion> donaciones;
    public void agregarDonacion(Donacion donacion){
        donaciones.add(donacion);
    }
}
