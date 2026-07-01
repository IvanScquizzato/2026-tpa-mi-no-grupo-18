package ar.edu.utn.frba.dds.logistica.main.events;

import ar.edu.utn.frba.dds.logistica.main.events.dto.InicioRutaEventDto;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Parada;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Ruta;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class InicioRutaEventPublisher {

    private static final org.slf4j.Logger log = LoggerFactory.getLogger(InicioRutaEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public InicioRutaEventPublisher(
      RabbitTemplate rabbitTemplate,
      @Value("${donatrack.events.exchange}") String exchange,
      @Value("${donatrack.events.routing-keys.inicio-ruta}") String routingKey
    ) {
      this.rabbitTemplate = rabbitTemplate;
      this.exchange = exchange;
      this.routingKey = routingKey;
    }

    public void publicarInicioRuta(Ruta ruta) {
        InicioRutaEventDto dto = convertirADtoSalida(ruta);
        try {
                                            // Estos dos parámetros son nuestro topic
            this.rabbitTemplate.convertAndSend(this.exchange, this.routingKey, dto);
            log.info("Evento de Inicio de Ruta publicado");
        } catch (Exception e) {
            log.error("Error publicando evento de Inicio de Ruta"); // agregar info de ruta para stacktrace
            throw new RuntimeException(e);
        }
    }

    public InicioRutaEventDto convertirADtoSalida(Ruta ruta) {
        List<Entrega> entregas = ruta.getParadas().stream().map(Parada::getEntrega).toList();
        Set<Long> donantesId = entregas.stream()
                .flatMap(entrega -> entrega.getDonacionesAEntregar().stream() )
                .map(Donacion::getDonanteId)
                .collect(Collectors.toSet());
        Set<String> entidadesBeneficiariasRazonSocial = entregas.stream()
                .map(Entrega::getRazonSocialEntidadBeneficiaria)
                .collect(Collectors.toSet());
        // TODO pasar también la URI del mapa interactivo con seguimiento de la entrega
        return new InicioRutaEventDto(ruta.getId(), entidadesBeneficiariasRazonSocial, donantesId);
    }
}
