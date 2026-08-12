package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.comunicadorServicios;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

@Component
public class PublicadorDonacionAsignada implements Observado {
  private final List<Observador> observadores;
  private static final Logger logger = Logger.getLogger(PublicadorDonacionAsignada.class.getName());

  public PublicadorDonacionAsignada(List<Observador> observadores) {
    this.observadores = new ArrayList<>(observadores);
  }

  @Override
  public void agregar(Observador observador) {
    observadores.add(observador);
  }

  @Override
  public void eliminar(Observador observador) {
    observadores.remove(observador);
  }

  @Override
  public void donacionAsignada(Donacion donacion, Necesidad necesidad) {
    this.observadores.forEach(observador -> {
      try {
        observador.donacionAsignada(donacion, necesidad);
      } catch (Exception e) {
        logger.warning("Error al notificar al observador " + observador.getClass().getSimpleName() + ": " + e.getMessage());
      }
    });
  }
}
