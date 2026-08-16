package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import org.springframework.context.annotation.Bean;


public class TipoNecesidadExtraordinaria implements TipoNecesidad{

  @Override
  public void aumentarCantidad(Necesidad necesidad, Double cantidad) {
    necesidad.setCantidadDonadaTotal(
        necesidad.getCantidadDonadaTotal() + cantidad
    );
  }

  @Override
  public Double getCantidadDonada(Necesidad necesidad) {
    return necesidad.getCantidadDonadaTotal();
  }

  @Override
  public TipoNecesidadEnum getTipoNecesidad() {
    return TipoNecesidadEnum.EXTRAORDINARIA;
  }

  @Override
  public Periodo getUltimoPeriodo(Necesidad necesidad) {
    return null;
  }

  @Override
  public void desasignar(Donacion donacion) {
    Necesidad necesidad = donacion.getNecesidad();
    necesidad.setCantidadDonadaTotal(
        necesidad.getCantidadDonadaTotal() - donacion.getCantidad()
    );
  }
}
