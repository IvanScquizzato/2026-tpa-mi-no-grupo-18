package ar.edu.utn.frba.dds.donaciones.main.events;

import ar.edu.utn.frba.dds.donaciones.main.events.dtos.InicioRutaEventDto;
import ar.edu.utn.frba.dds.donaciones.main.services.DonacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class InicioRutaListener {

    private static final Logger log = LoggerFactory.getLogger(InicioRutaListener.class);
    private final DonacionService donacionService;

    public InicioRutaListener(DonacionService donacionService) {
        this.donacionService = donacionService;
    }

    @RabbitListener(queues = "${donatrack.events.queues.inicio-ruta}")
    public void onInicioRuta(InicioRutaEventDto event) {
        log.info("Procesando inicio de ruta");
        donacionService.notificarDonanteEntidadBeneficiaria(event);
    }
}
