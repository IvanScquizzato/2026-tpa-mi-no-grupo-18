package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.paqueteBroker;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.IPaquete;
import java.time.LocalDateTime;
import java.util.Map;

public class PaqueteBroker implements IPaquete {
  LocalDateTime fechaDeCreacion;
  String routingKey;
  byte[] payload;
  PropertiesBroker properties;
  Map<String, String> headers;

  public PaqueteBroker( String routingKey, byte[] payload, PropertiesBroker properties, Map<String, String> headers) {
    this.fechaDeCreacion = LocalDateTime.now();
    this.routingKey = routingKey;
    this.payload = payload;
    this.properties = properties;
    this.headers = headers;
  }

  @Override
  public LocalDateTime obtenerFecha() {
    return this.fechaDeCreacion;
  }

}
