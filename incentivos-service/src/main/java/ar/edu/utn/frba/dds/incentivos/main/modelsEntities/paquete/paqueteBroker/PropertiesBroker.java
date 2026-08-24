package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.paqueteBroker;

public record PropertiesBroker(
    String contentType,
    String correlationId,
    Integer prioridad,
    String replyTo
) {}
