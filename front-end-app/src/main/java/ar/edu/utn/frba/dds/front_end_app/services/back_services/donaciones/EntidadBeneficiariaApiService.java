package ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones;

import ar.edu.utn.frba.dds.front_end_app.dto.CategoriaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.CategoriaResponseSinSubcategoria;
import ar.edu.utn.frba.dds.front_end_app.dto.SubcategoriaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonacionResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonanteDto;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.NecesidadDTO;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.NecesidadRequest;
import ar.edu.utn.frba.dds.front_end_app.services.internal.WebApiCallerService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EntidadBeneficiariaApiService {

    private static final Logger log = LoggerFactory.getLogger(EntidadBeneficiariaApiService.class);
    private final String donacionesServiceUrl;
    private final WebApiCallerService webApiCallerService;

    public EntidadBeneficiariaApiService(
        @Value("${donaciones.service.url:http://localhost:8080/donaciones-service}") String donacionesServiceUrl,
        WebApiCallerService webApiCallerService) {
        this.donacionesServiceUrl = donacionesServiceUrl;
        this.webApiCallerService = webApiCallerService;
    }

    // con WebApiCallerService para que viaje el token del admin
    public EntidadBeneficiariaDTO crear(EntidadBeneficiariaRequest request) {
        String url = donacionesServiceUrl + "/entidades-beneficiarias";
        log.info("Llamando a donaciones-service en: {}", url);
        return webApiCallerService.post(url, request, EntidadBeneficiariaDTO.class);
    }

    public EntidadBeneficiariaDTO getById(Long id) {
        return webApiCallerService.get(donacionesServiceUrl + "/entidades-beneficiarias/" + id.toString(), EntidadBeneficiariaDTO.class);
    }
    public List<NecesidadDTO> getNecesidadesByIdEntidad(Long idEntidad) {
        return webApiCallerService.getList(donacionesServiceUrl + "/entidades-beneficiarias/" + idEntidad.toString() + "/necesidades", NecesidadDTO.class);
    }
    public List<CategoriaResponseSinSubcategoria> getCategorias() {
        return webApiCallerService.getList(donacionesServiceUrl + "/categorias?incluirSubcategorias=false", CategoriaResponseSinSubcategoria.class);
    }
    public NecesidadDTO getNecesidadById(Long idEntidad){
        return webApiCallerService.get(donacionesServiceUrl + "/entidades-beneficiarias/" + "necesidades/" + idEntidad.toString(), NecesidadDTO.class);
    }
    public List<SubcategoriaResponse> getSubcategorias(Long categoriaId) {
        return webApiCallerService.getList(donacionesServiceUrl + "/subcategorias?categoriaId=" + categoriaId.toString(), SubcategoriaResponse.class);
    }
    public void crearNecesidad(Long entidadId, NecesidadRequest necesidad){
        webApiCallerService.post(donacionesServiceUrl + "/entidades-beneficiarias/" + entidadId.toString() + "/necesidades", necesidad, Void.class);
    }
    public List<DonacionResponse> getDonacionesByIdEntidad(Long idEntidad){
        return webApiCallerService.getList(donacionesServiceUrl + "/entidades-beneficiarias/" + idEntidad.toString() + "/donaciones", DonacionResponse.class);
    }
    public EntidadBeneficiariaDTO obtenerPorIdUsuarioAuth(Long idUsuarioAuth) {
        if (idUsuarioAuth == null) {
            return null;
        }
        return webApiCallerService.get(donacionesServiceUrl + "/entidades-beneficiarias/usuario/" + idUsuarioAuth, EntidadBeneficiariaDTO.class);
    }
}