package ar.edu.utn.frba.dds.common.messaging;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record NotificationDto(
    UUID eventId,
    EventsTypeEnum eventsTypeEnum,
    String origin,
    LocalDateTime date,
    Long idDestinatarioOrigen,
    String tipoDestinatario,
    String nombreDestinatario,
    List<ContactMethodDto> contacts,
    String detalleDonacion,
    String nombreEntidad,
    String nombreMision,
    String nombreCategoria,
    String urlSeguimiento,
    String camionInfo,
    String motivoFalla,
    Map<String, String> extraData
) {
    // Constructor de compatibilidad para evitar roturas con llamadas legadas
    public NotificationDto(
        UUID eventId,
        EventsTypeEnum eventsTypeEnum,
        String origin,
        LocalDateTime date,
        String name,
        List<ContactMethodDto> contacts,
        String message,
        String donationDetail,
        String entityName,
        Map<String, String> extraData
    ) {
        this(
            eventId,
            eventsTypeEnum,
            origin,
            date,
            null,
            null,
            name,
            contacts,
            donationDetail,
            entityName,
            null,
            null,
            null,
            null,
            null,
            extraData
        );
    }

    // Métodos alias para mantener compatibilidad con getters de listeners existentes
    public String name() {
        return nombreDestinatario;
    }

    public String donationDetail() {
        return detalleDonacion;
    }

    public String entityName() {
        return nombreEntidad;
    }

    public String message() {
        if (extraData != null && extraData.containsKey("mensaje")) {
            return extraData.get("mensaje");
        }
        return detalleDonacion;
    }
}
