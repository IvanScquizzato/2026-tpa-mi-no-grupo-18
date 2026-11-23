package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class TipoNecesidadExtraordinaria implements TipoNecesidad{
  private static final Logger log = LoggerFactory.getLogger(TipoNecesidadExtraordinaria.class);

  @Override
  public void aumentarCantidad(Necesidad necesidad, Double cantidad, List<Periodo> periodos) {
    double anterior = necesidad.getCantidadDonadaTotal();
    double nueva = anterior + cantidad;
    necesidad.setCantidadDonadaTotal(nueva);
    boolean satisfecha = necesidad.getCantidad() != null && nueva >= necesidad.getCantidad();
    if (satisfecha) {
      log.info("[Flujo 7] Necesidad extraordinaria necesidadId={} alcanzó estado SATISFECHA ({}/{}): no volverá a demandar bienes.",
          necesidad.getId(), nueva, necesidad.getCantidad());
    } else {
      log.debug("[Flujo 7] Cobertura parcial en necesidad extraordinaria necesidadId={}: {} -> {} de {} (restante={}).",
          necesidad.getId(), anterior, nueva, necesidad.getCantidad(),
          necesidad.getCantidad() != null ? Math.max(0.0, necesidad.getCantidad() - nueva) : null);
    }
  }

  @Override
  public Double getCantidadDonada(Necesidad necesidad, List<Periodo> periodos) {
    return necesidad.getCantidadDonadaTotal();
  }

  @Override
  public TipoNecesidadEnum getTipoNecesidad() {
    return TipoNecesidadEnum.EXTRAORDINARIA;
  }

  @Override
  public Periodo getUltimoPeriodo(Necesidad necesidad, List<Periodo> periodos) {
    return null;
  }

  @Override
  public void desasignar(Donacion donacion) {
    Necesidad necesidad = donacion.getNecesidad();
    double anterior = necesidad.getCantidadDonadaTotal();
    double nueva = anterior - donacion.getCantidad();
    necesidad.setCantidadDonadaTotal(nueva);
    log.debug("[Flujo 7] [Flujo Error 3] Reversión en necesidad extraordinaria necesidadId={}: {} -> {} (objetivo={}).",
        necesidad.getId(), anterior, nueva, necesidad.getCantidad());
  }

  @Override
  public void actualizarPeriodos(Necesidad necesidad, List<Periodo> periodos) {
    return;
  }

  @Override
  public String obtenerNombre() {
    return "Extraordinaria";
  }


}
