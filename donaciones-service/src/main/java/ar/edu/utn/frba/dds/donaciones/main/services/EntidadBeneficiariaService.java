package ar.edu.utn.frba.dds.donaciones.main.services;

import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.*;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;

import java.util.List;

public interface EntidadBeneficiariaService {
  public List<EntidadBeneficiariaResponse> obtenerTodas();
  public EntidadBeneficiariaResponse findById(Long id);
  public EntidadBeneficiariaResponse crear(EntidadBeneficiariaRequest request);
  public EntidadBeneficiariaResponse actualizar(Long id, EntidadBeneficiariaRequest request);
  public void eliminar(Long id);
  public void agregarNecesidad(Long id, NecesidadRequest request);
  public void eliminarNecesidad(Long id, Long idNecesidad);
  public EntidadBeneficiaria findByRazonSocial(String razonSocial);
}
