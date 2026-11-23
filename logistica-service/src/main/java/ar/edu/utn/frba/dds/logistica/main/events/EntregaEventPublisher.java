package ar.edu.utn.frba.dds.logistica.main.events;

import ar.edu.utn.frba.dds.common.messaging.RabbitMessagePublisher;
import ar.edu.utn.frba.dds.logistica.main.events.dto.EntregaEventDto;
import ar.edu.utn.frba.dds.logistica.main.events.dto.MensajeDonanteDto;
import ar.edu.utn.frba.dds.logistica.main.events.dto.MensajeEntidadBeneficiariaDto;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.Entrega;
import java.util.List;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class EntregaEventPublisher {

    private static final org.slf4j.Logger log = LoggerFactory.getLogger(EntregaEventPublisher.class);

    private final RabbitMessagePublisher rabbitMessagePublisher;
    private final String routingKeyEntregaExito;
    private final String routingKeyEntregaNoSatisfactoria;

    public EntregaEventPublisher(
        RabbitMessagePublisher rabbitMessagePublisher, @Value("${donatrack.events.routing-keys.entrega-exito}") String routingKeyEntregaExito,
        @Value("${donatrack.events.routing-keys.entrega-no-satisfactoria}") String routingKeyEntregaNoSatisfactoria
    ) {
      this.rabbitMessagePublisher = rabbitMessagePublisher;

      this.routingKeyEntregaExito = routingKeyEntregaExito;
        this.routingKeyEntregaNoSatisfactoria = routingKeyEntregaNoSatisfactoria;
    }

    public void publicarEntregaExitosa(Entrega entrega) {
        EntregaEventDto dto = convertirADto(
                entrega,
                "Tu donación fue entregada con éxito",
                "La donación asignada a su institución fue entregada con éxito"
        );
        publicar(dto, routingKeyEntregaExito, "[Flujo 6]", "Entrega Exitosa");
    }

    public void publicarEntregaNoSatisfactoria(Entrega entrega, String observaciones) {
        String detalle = (observaciones == null || observaciones.isBlank()) ? "" : ": " + observaciones;
        EntregaEventDto dto = convertirADto(
                entrega,
                "La entrega de tu donación no pudo realizarse" + detalle,
                "La entrega de la donación asignada a su institución no pudo realizarse" + detalle
        );
        publicar(dto, routingKeyEntregaNoSatisfactoria, "[Flujo Error 3]", "Entrega No Satisfactoria");
    }

    private void publicar(EntregaEventDto dto, String routingKey, String flujoTag, String descripcion) {
        try {
            this.rabbitMessagePublisher.publish(routingKey, dto);
            log.info("{} [RabbitMQ] Evento de {} publicado: entregaId={}, routingKey='{}', donantes={}, entidades={}.",
                    flujoTag, descripcion, dto.entregaId(), routingKey,
                    dto.mensajeDonantes() != null ? dto.mensajeDonantes().size() : 0,
                    dto.mensajeEntidadesBeneficiarias() != null ? dto.mensajeEntidadesBeneficiarias().size() : 0);
        } catch (Exception e) {
            log.error("{} [RabbitMQ] Error publicando evento de {} (entregaId={}, routingKey='{}'): {}",
                    flujoTag, descripcion, dto.entregaId(), routingKey, e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    private EntregaEventDto convertirADto(Entrega entrega, String mensajeDonante, String mensajeEntidad) {
        List<MensajeDonanteDto> mensajeDonanteDtos = entrega.getDonacionesAEntregar().stream()
                .map(donacion -> new MensajeDonanteDto(donacion.getDonanteId(), mensajeDonante))
                .toList();
        List<MensajeEntidadBeneficiariaDto> mensajeEntidadDtos = (entrega.getRazonSocialEntidadBeneficiaria() != null && !entrega.getRazonSocialEntidadBeneficiaria().isBlank())
                ? List.of(new MensajeEntidadBeneficiariaDto(entrega.getRazonSocialEntidadBeneficiaria(), mensajeEntidad))
                : List.of();
        return new EntregaEventDto(entrega.getId(), mensajeEntidadDtos, mensajeDonanteDtos);
    }
}
