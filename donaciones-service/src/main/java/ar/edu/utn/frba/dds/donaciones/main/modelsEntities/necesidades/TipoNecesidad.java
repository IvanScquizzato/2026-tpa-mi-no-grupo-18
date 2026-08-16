package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import org.springframework.context.annotation.Bean;


public interface TipoNecesidad {
  public void aumentarCantidad(Necesidad necesidad, Double cantidad);

  public Double getCantidadDonada(Necesidad necesidad);

  public TipoNecesidadEnum getTipoNecesidad();

  public Periodo getUltimoPeriodo(Necesidad necesidad);

  public void desasignar(Donacion donacion);
}