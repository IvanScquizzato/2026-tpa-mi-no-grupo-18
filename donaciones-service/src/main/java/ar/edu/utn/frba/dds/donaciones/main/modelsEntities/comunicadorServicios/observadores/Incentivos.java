package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.comunicadorServicios.observadores;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.comunicadorServicios.Observador;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.comunicadorServicios.observadores.adapters.IncentivosAdapter;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;
import org.springframework.stereotype.Component;

@Component
public class Incentivos implements Observador {
  private final IncentivosAdapter incentivosAdapter;

  public Incentivos(IncentivosAdapter incentivosAdapter) {
    this.incentivosAdapter = incentivosAdapter;
  }

  @Override
  public void donacionAsignada(Donacion donacion, Necesidad necesidad) {
    String razonSocial = necesidad.getEntidadBeneficiaria() != null ? necesidad.getEntidadBeneficiaria().getRazonSocial() : null;
    incentivosAdapter.donacionAsignada(donacion.getId(), razonSocial);
  }
}
