package ar.edu.utn.frba.dds.donaciones.main.services;

import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.DonanteCreateRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.DonanteResponse;

import java.util.List;

public interface DonanteService {

  public List<DonanteResponse> obtenerTodos();
  public DonanteResponse buscarPorId(Long id);
  public DonanteResponse agregarDonante(DonanteCreateRequest donanteCreateRequest);
  public void eliminarDonante(Long id);
  public void verificarInactividadDonantes();
}
