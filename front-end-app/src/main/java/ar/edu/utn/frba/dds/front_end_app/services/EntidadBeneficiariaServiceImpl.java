package ar.edu.utn.frba.dds.front_end_app.services;

import ar.edu.utn.frba.dds.front_end_app.dto.CategoriaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.CategoriaResponseSinSubcategoria;
import ar.edu.utn.frba.dds.front_end_app.dto.SubcategoriaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.SubcategoriaSimpleResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.NecesidadDTO;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.NecesidadRequest;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.EntidadBeneficiariaApiService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EntidadBeneficiariaServiceImpl {
  private final EntidadBeneficiariaApiService entidadBeneficiariaApiService;

  public EntidadBeneficiariaServiceImpl(EntidadBeneficiariaApiService entidadBeneficiariaApiService) {
    this.entidadBeneficiariaApiService = entidadBeneficiariaApiService;
  }
  public EntidadBeneficiariaDTO getEntidadById(Long id){
    return entidadBeneficiariaApiService.getById(id);
  }
  public List<NecesidadDTO> getNecesidadesByIdEntidad(Long idEntidad){
    return entidadBeneficiariaApiService.getNecesidadesByIdEntidad(idEntidad);
  }
  public NecesidadDTO getNecesidadById(Long idNecesidad){
    return entidadBeneficiariaApiService.getNecesidadById(idNecesidad);
  }
  public List<SubcategoriaResponse> getSubcategorias(Long categoriaId){
    return entidadBeneficiariaApiService.getSubcategorias(categoriaId);
  }
  public List<CategoriaResponseSinSubcategoria> getCategorias(){
    return entidadBeneficiariaApiService.getCategorias();
  }
  public void crearNecesidad(Long entidadId, NecesidadRequest necesidad){
    entidadBeneficiariaApiService.crearNecesidad(entidadId, necesidad);
  }
}
