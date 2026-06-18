package ar.edu.utn.frba.dds.logisticaService.schedulers;

import ar.edu.utn.frba.dds.logisticaService.main.services.CamionService;
import ar.edu.utn.frba.dds.logisticaService.main.services.PlanificadorDeRutasService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RutasScheduler {
    private final PlanificadorDeRutasService planificadorDeRutasService;
    RutasScheduler(PlanificadorDeRutasService planificadorDeRutasService){
        this.planificadorDeRutasService = planificadorDeRutasService;
    }


    @Scheduled(cron="0 1 * * *")
    private void generarRutas(){
        planificadorDeRutasService.generarRutas();
    }

    @Scheduled(cron = "0 0 * * *")
    private void tratarPedidosNoRecibidos(){
        planificadorDeRutasService.tratarPedidosNoRecibidos();
    }
}
