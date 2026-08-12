package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.comunicadorServicios;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;

public interface Observado {
  public void agregar(Observador observador);
  public void eliminar(Observador observador);
  public void donacionAsignada(Donacion donacion, Necesidad necesidad);
}
