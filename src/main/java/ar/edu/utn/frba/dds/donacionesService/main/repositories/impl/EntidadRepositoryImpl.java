package ar.edu.utn.frba.dds.donacionesService.main.repositories.impl;


import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donacionesService.main.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.donacionesService.main.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class EntidadRepositoryImpl implements EntidadBeneficiariaRepository {
  private final List<EntidadBeneficiaria> entidadesBeneficiarias = new ArrayList<>();
  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

  public List<EntidadBeneficiaria> findAll(){
    return new ArrayList<>(entidadesBeneficiarias);
  }

  @Override
  public Optional<EntidadBeneficiaria> findById(Long id){
    return entidadesBeneficiarias.stream().filter(entidad-> entidad.getId().equals(id)).findFirst();
  }

  @Override
  public void guardar(EntidadBeneficiaria entidad){
    if(entidad.getId() == null){
      entidad.setId(generadorId.siguiente());
      entidadesBeneficiarias.add(entidad);
    }else{
      this.findById(entidad.getId()).ifPresent(entidadBeneficiariaSinActualizar->{
        entidadesBeneficiarias.remove(entidadBeneficiariaSinActualizar);
        entidadesBeneficiarias.add(entidad);
      });
    }
  }

  @Override
  public void eliminar(Long id){
    this.findById(id).ifPresent(entidadesBeneficiarias::remove);
  }
}
