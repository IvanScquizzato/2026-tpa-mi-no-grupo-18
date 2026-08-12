package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.comunicadorServicios.observadores;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.comunicadorServicios.Observador;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.comunicadorServicios.observadores.adapters.LogisticaAdapter;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;
import org.springframework.stereotype.Component;

@Component
public class ObservadorLogistica implements Observador {
  private final LogisticaAdapter logisticaAdapter;

  public ObservadorLogistica(LogisticaAdapter logisticaAdapter) {
    this.logisticaAdapter = logisticaAdapter;
  }

  @Override
  public void donacionAsignada(Donacion donacion, Necesidad necesidad) {
    var entidad = necesidad != null ? necesidad.getEntidadBeneficiaria() : null;
    var direccion = entidad != null ? entidad.getDireccion() : null;

    Long idDonacion = donacion != null ? donacion.getId() : null;
    Long idDonante = donacion != null ? donacion.getIdDonante() : null;
    String subcategoria = (donacion != null && donacion.getSubcategoria() != null) 
        ? donacion.getSubcategoria().getNombre() 
        : null;
    Double cantidad = donacion != null ? donacion.getCantidad() : null;
    java.time.LocalDate fechaVencimiento = donacion != null ? donacion.fechaMasProximaDeVencimiento() : null;

    String razonSocialEntidad = entidad != null ? entidad.getRazonSocial() : null;
    Long idEntidad = entidad != null ? entidad.getId() : null;
    String direccionTexto = direccion != null ? direccion.toString() : null;
    Double latitud = direccion != null ? direccion.getLatitud() : null;
    Double longitud = direccion != null ? direccion.getLongitud() : null;

    logisticaAdapter.donacionAsignada(
        idDonacion,
        idDonante,
        subcategoria,
        cantidad,
        fechaVencimiento,
        razonSocialEntidad,
        idEntidad,
        direccionTexto,
        latitud,
        longitud
    );
  }
}
