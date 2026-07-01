package ar.edu.utn.frba.dds.logisticaService.schedulers;

import ar.edu.utn.frba.dds.logisticaService.main.services.CamionService;
import ar.edu.utn.frba.dds.logisticaService.main.services.PlanificadorDeRutasService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.locks.ReentrantLock;

@Component
public class RutasScheduler {
    private final PlanificadorDeRutasService planificadorDeRutasService;

    private final ReentrantLock lock = new ReentrantLock();

    RutasScheduler(PlanificadorDeRutasService planificadorDeRutasService){
        this.planificadorDeRutasService = planificadorDeRutasService;
    }


    //@Scheduled(cron="1 * * * * *")
    @Scheduled(initialDelay = 5000, fixedDelay = Long.MAX_VALUE)
    private void generarRutas(){

        lock.lock();
        System.out.println("generando rutas");
        try{
            planificadorDeRutasService.generarRutas();
        }
        finally{
            lock.unlock();
        }
    }

    //@Scheduled(cron = "0 0 0 * * *")
    @Scheduled(initialDelay = 5000, fixedDelay = Long.MAX_VALUE)
    private void tratarPedidosNoRecibidos(){

        lock.lock();
        System.out.println("Tratando no recibidos");
        try{
            planificadorDeRutasService.tratarPedidosNoRecibidos();
        }
        finally {
            lock.unlock();
        }
    }
}
