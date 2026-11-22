package ar.edu.utn.frba.dds.front_end_app.scheduler;

import ar.edu.utn.frba.dds.front_end_app.dto.rutas.TruckPositionDto;
import ar.edu.utn.frba.dds.front_end_app.services.rutas.SimulationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TruckTrackingScheduler {

    private static final Logger log = LoggerFactory.getLogger(TruckTrackingScheduler.class);
    private final SimpMessagingTemplate messagingTemplate;
    private final SimulationService simulationService;

    public TruckTrackingScheduler(SimpMessagingTemplate messagingTemplate, SimulationService simulationService) {
        this.messagingTemplate = messagingTemplate;
        this.simulationService = simulationService;
    }

    @Scheduled(fixedRate = 1000)
    public void emitirPosicionCamion() {
        if (!simulationService.hasActiveSimulation()) {
            return;
        }

        TruckPositionDto posicion = simulationService.getNextPosition();
        if (posicion != null) {
            if (!posicion.isEnParada()) {
                log.debug("[Flujo 6] [WebSocket] Emitiendo posición en /topic/posicion-camion: camionId={}, rutaId={}, estado={}, progreso={}%, lat={}, lng={}.",
                        posicion.getCamionId(), posicion.getRutaId(), posicion.getEstado(),
                        posicion.getPorcentaje(), posicion.getLatitud(), posicion.getLongitud());
            }
            messagingTemplate.convertAndSend("/topic/posicion-camion", posicion);
        }
    }
}
