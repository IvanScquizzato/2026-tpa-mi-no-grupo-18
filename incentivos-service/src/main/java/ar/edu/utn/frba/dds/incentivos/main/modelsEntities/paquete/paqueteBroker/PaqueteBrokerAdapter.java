package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.paqueteBroker;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.IPaqueteAdapter;
import org.springframework.stereotype.Component;

@Component
public class PaqueteBrokerAdapter implements IPaqueteAdapter<PaqueteBroker> {

  @Override
  public void enviar(PaqueteBroker paquete){

  }

  @Override
  public Class<PaqueteBroker> tipoDePaqueteSoportado() {
    return PaqueteBroker.class;
  }

}
