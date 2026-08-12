package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.comunicadorServicios.observadores.adapters;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;

import java.time.LocalDate;

public interface LogisticaAdapter {
  void donacionAsignada(Long idDonacion, Long idDonante, String subcategoriaDonacion, Double cantidad, LocalDate fechaVencimiento, String razonSocialEntidad, Long idEntidad, String direccionEntidad, Double latitud, Double longitud);
}
