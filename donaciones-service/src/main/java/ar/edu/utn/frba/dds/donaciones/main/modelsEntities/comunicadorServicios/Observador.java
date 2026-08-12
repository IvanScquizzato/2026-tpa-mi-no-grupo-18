package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.comunicadorServicios;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;

public interface Observador {
  void donacionAsignada(Donacion donacion, Necesidad necesidad);

}
