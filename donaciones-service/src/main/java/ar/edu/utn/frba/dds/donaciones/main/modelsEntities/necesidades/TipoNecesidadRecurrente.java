package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class TipoNecesidadRecurrente implements TipoNecesidad{
  private static final Logger log = LoggerFactory.getLogger(TipoNecesidadRecurrente.class);

  @Override
  public void aumentarCantidad(Necesidad necesidad, Double cantidad, List<Periodo> periodos) {
    this.actualizarPeriodos(necesidad, periodos);
    necesidad.getHistorialPeriodos().getLast().setCantidadDonada(
      necesidad.getHistorialPeriodos().getLast().getCantidadDonada() + cantidad
    );

  }

  @Override
  public Double getCantidadDonada(Necesidad necesidad, List<Periodo> periodos) {
    this.actualizarPeriodos(necesidad, periodos);
    return necesidad.getHistorialPeriodos().getLast().getCantidadDonada();
  }

  @Override
  public TipoNecesidadEnum getTipoNecesidad() {
    return TipoNecesidadEnum.RECURRENTE;
  }

  @Override
  public Periodo getUltimoPeriodo(Necesidad necesidad, List<Periodo> periodos) {
    this.actualizarPeriodos(necesidad, periodos);
    return necesidad.getHistorialPeriodos().getLast();
  }

  @Override
  public void desasignar(Donacion donacion) {
    donacion.getPeriodo().setCantidadDonada(
        donacion.getPeriodo().getCantidadDonada() - donacion.getCantidad()
    );
  }


  public void actualizarPeriodos(Necesidad necesidad, List<Periodo> periodos){
    LocalDate fechaActual = AppClock.now().toLocalDate();
    while(periodos.isEmpty()
          || periodos.getLast().getFechaFin().isBefore(fechaActual)){
        if (periodos.isEmpty()){
          Periodo inicial = new Periodo(
              necesidad.getPeriodoCorrespondiente(),
              necesidad.getInicioRecurrencia(),
              0.0,
              necesidad);
          periodos.add(inicial);
          log.info("[Flujo 2] [Flujo 7] Primer período inicializado para necesidad recurrente (necesidadId={}, inicio={}, fin={}, cantidadObjetivo={}).",
              necesidad.getId(), inicial.getFechaInicio(), inicial.getFechaFin(), necesidad.getCantidad());
        }
        else{
          Periodo renovado = new Periodo(
              necesidad.getPeriodoCorrespondiente(),
              periodos.getLast().getFechaFin(),
              0.0,
              necesidad);
          periodos.add(renovado);
          log.info("[Flujo 2] [Flujo 7] Renovación automática de período para necesidad recurrente (necesidadId={}, nuevoInicio={}, nuevoFin={}, cantidadObjetivo={}, fechaActual={}).",
              necesidad.getId(), renovado.getFechaInicio(), renovado.getFechaFin(), necesidad.getCantidad(), fechaActual);
        }

      }
  }

  @Override
  public String obtenerNombre() {
    return "Recurrente";
  }
}
