package ar.edu.utn.frba.dds.logisticaService.main.services;

import ar.edu.utn.frba.dds.logisticaService.main.dtos.entrega.RoutingResult;

public interface PlanificadorDeRutasService {
    void generarRutas();
    void procesarRutas(RoutingResult result);
    void tratarPedidosNoRecibidos();
}
