package ar.edu.utn.frba.dds.donacionesService.main.services;

import ar.edu.utn.frba.dds.donacionesService.main.dtos.entidadBeneficiaria.*;

import java.util.List;

public interface EntidadBeneficiariaService {
  public List<EntidadBeneficiariaResponse> obtenerTodas();
  public EntidadBeneficiariaResponse findById(Long id);
  public EntidadBeneficiariaResponse crear(EntidadBeneficiariaRequest request);
  public EntidadBeneficiariaResponse actualizar(Long id, EntidadBeneficiariaRequest request);
  public void eliminar(Long id);
  public void agregarNecesidad(Long id, NecesidadRequest request);
  public void eliminarNecesidad(Long id, Long idNecesidad);
}
