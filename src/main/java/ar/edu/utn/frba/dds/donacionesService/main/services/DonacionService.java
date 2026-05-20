package ar.edu.utn.frba.dds.donacionesService.main.services;

import ar.edu.utn.frba.dds.donacionesService.main.dtos.donacion.CambiarEstadoRequest;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.donacion.CrearDonacionRequest;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.donacion.DonacionResponse;

import java.util.List;

public interface DonacionService {

  public List<DonacionResponse> obtenerTodas();
  public List<DonacionResponse> obtenerDonaciones(Long id);
  public List<DonacionResponse> crearDonacion(CrearDonacionRequest request);
  public void eliminarDonacion(Long id);
  public DonacionResponse actualizarEstado(Long id, CambiarEstadoRequest request);
}
