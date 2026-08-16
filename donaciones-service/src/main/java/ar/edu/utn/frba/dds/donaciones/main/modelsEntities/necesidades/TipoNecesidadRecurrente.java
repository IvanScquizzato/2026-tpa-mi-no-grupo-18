package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.cglib.core.Local;
import org.springframework.context.annotation.Bean;


public class TipoNecesidadRecurrente implements TipoNecesidad{
  @Override
  public void aumentarCantidad(Necesidad necesidad, Double cantidad) {
    this.actualizarHistorialPeriodos(necesidad, LocalDate.now());
    necesidad.getHistorialPeriodos().getLast().setCantidadDonada(
      necesidad.getHistorialPeriodos().getLast().getCantidadDonada() + cantidad
    );

  }

  @Override
  public Double getCantidadDonada(Necesidad necesidad) {
    this.actualizarHistorialPeriodos(necesidad, LocalDate.now());
    return necesidad.getHistorialPeriodos().getLast().getCantidadDonada();
  }

  @Override
  public TipoNecesidadEnum getTipoNecesidad() {
    return TipoNecesidadEnum.RECURRENTE;
  }

  @Override
  public Periodo getUltimoPeriodo(Necesidad necesidad) {
    this.actualizarHistorialPeriodos(necesidad, LocalDate.now());
    return necesidad.getHistorialPeriodos().getLast();
  }

  @Override
  public void desasignar(Donacion donacion) {
    donacion.getPeriodo().setCantidadDonada(
        donacion.getPeriodo().getCantidadDonada() - donacion.getCantidad()
    );
  }

  private void actualizarHistorialPeriodos(Necesidad necesidad, LocalDate fechaActual){
      while(necesidad.getHistorialPeriodos().isEmpty()
          || necesidad.getHistorialPeriodos().getLast().getFechaFin().isBefore(fechaActual)){
        if (necesidad.getHistorialPeriodos().isEmpty()){
          necesidad.getHistorialPeriodos().add(
              new Periodo(
                  0L,
                  necesidad.getPeriodoCorrespondiente(),
                  necesidad.getInicioRecurrencia(),
                  0.0)
          );
        }
        else{
          necesidad.getHistorialPeriodos().add(
              new Periodo(
                  (long) necesidad.getHistorialPeriodos().size(),
                  necesidad.getPeriodoCorrespondiente(),
                  necesidad.getHistorialPeriodos().getLast().getFechaFin(),
                  0.0)
          );
        }
      }
  }
}
