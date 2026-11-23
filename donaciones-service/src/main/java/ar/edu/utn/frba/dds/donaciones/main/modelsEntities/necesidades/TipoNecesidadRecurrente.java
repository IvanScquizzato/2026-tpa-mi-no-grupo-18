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
    Periodo periodoVigente = necesidad.getHistorialPeriodos().getLast();
    double anterior = periodoVigente.getCantidadDonada();
    double nueva = anterior + cantidad;
    periodoVigente.setCantidadDonada(nueva);
    log.debug("[Flujo 7] Balance de período vigente ({}..{}) actualizado para necesidad recurrente necesidadId={}: {} -> {} de {} (satisfechaEnPeriodo={}).",
        periodoVigente.getFechaInicio(), periodoVigente.getFechaFin(), necesidad.getId(),
        anterior, nueva, necesidad.getCantidad(),
        necesidad.getCantidad() != null && nueva >= necesidad.getCantidad());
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
    Periodo periodo = donacion.getPeriodo();
    double anterior = periodo.getCantidadDonada();
    double nueva = anterior - donacion.getCantidad();
    periodo.setCantidadDonada(nueva);
    log.debug("[Flujo 7] [Flujo Error 3] Reversión en período ({}..{}) para necesidad recurrente (donacionId={}): {} -> {}.",
        periodo.getFechaInicio(), periodo.getFechaFin(), donacion.getId(), anterior, nueva);
  }


  public void actualizarPeriodos(Necesidad necesidad, List<Periodo> periodos){
    LocalDate fechaActual = AppClock.now().toLocalDate();
    int renovados = 0;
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
          renovados++;
          log.info("[Flujo 2] [Flujo 7] Renovación automática de período para necesidad recurrente (necesidadId={}, nuevoInicio={}, nuevoFin={}, cantidadObjetivo={}, fechaActual={}).",
              necesidad.getId(), renovado.getFechaInicio(), renovado.getFechaFin(), necesidad.getCantidad(), fechaActual);
        }

      }
    if (renovados > 0) {
      Periodo vigente = periodos.getLast();
      log.info("[Flujo 7] Demanda vigente restablecida automáticamente para necesidad recurrente necesidadId={}: {} período(s) nuevo(s), período actual {}..{}, demandaObjetivo={}, donadaEnPeriodo={}.",
          necesidad.getId(), renovados, vigente.getFechaInicio(), vigente.getFechaFin(),
          necesidad.getCantidad(), vigente.getCantidadDonada());
    }
  }

  @Override
  public String obtenerNombre() {
    return "Recurrente";
  }
}
