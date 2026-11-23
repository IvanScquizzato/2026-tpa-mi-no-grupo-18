package ar.edu.utn.frba.dds.logistica.schedulers;

import ar.edu.utn.frba.dds.logistica.main.services.PlanificadorDeRutasService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RutasScheduler {
    private final PlanificadorDeRutasService planificadorDeRutasService;

    public RutasScheduler(PlanificadorDeRutasService planificadorDeRutasService){
        this.planificadorDeRutasService = planificadorDeRutasService;
    }

    @Scheduled(initialDelay = 30000, fixedDelay = 30000)
    public void generarRutas(){
        long inicioMs = System.currentTimeMillis();
        log.debug("[Flujo 5] [Scheduler] Ciclo programado de generación de rutas iniciado.");
        try {
            planificadorDeRutasService.generarRutas();
            log.debug("[Flujo 5] [Scheduler] Ciclo programado de generación de rutas finalizado en {} ms.",
                    System.currentTimeMillis() - inicioMs);
        } catch (Exception e) {
            log.error("[Flujo 5] [Scheduler] Error en ciclo de generación de rutas: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Scheduled(initialDelay = 30000, fixedDelay = 30000)
    public void tratarPedidosNoRecibidos(){
        long inicioMs = System.currentTimeMillis();
        log.debug("[Flujo 5] [Scheduler] Ciclo programado de polling de rutas pendientes iniciado.");
        try {
            planificadorDeRutasService.tratarPedidosNoRecibidos();
            log.debug("[Flujo 5] [Scheduler] Ciclo programado de polling de rutas pendientes finalizado en {} ms.",
                    System.currentTimeMillis() - inicioMs);
        } catch (Exception e) {
            log.error("[Flujo 5] [Scheduler] Error en ciclo de polling de rutas pendientes: {}", e.getMessage(), e);
            throw e;
        }
    }
}
