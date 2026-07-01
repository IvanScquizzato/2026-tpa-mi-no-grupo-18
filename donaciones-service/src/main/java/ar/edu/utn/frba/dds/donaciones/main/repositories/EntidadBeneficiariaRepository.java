package ar.edu.utn.frba.dds.donaciones.main.repositories;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;

import java.util.List;
import java.util.Optional;

public interface EntidadBeneficiariaRepository {
  public List<EntidadBeneficiaria> findAll();
  public Optional<EntidadBeneficiaria> findById(Long id);
  public void guardar(EntidadBeneficiaria entidad);
  public void eliminar(Long id);
  public List<Necesidad> findAllNecesidades();
  public Optional<Necesidad> findNecesidadById(Long id);
  public Optional<EntidadBeneficiaria> findByRazonSocial(String razonSocial);
}
