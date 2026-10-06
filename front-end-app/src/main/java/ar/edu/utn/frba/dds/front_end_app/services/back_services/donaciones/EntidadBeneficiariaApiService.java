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
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class EntidadBeneficiariaApiService {

    private static final Logger log = LoggerFactory.getLogger(EntidadBeneficiariaApiService.class);
    private final String donacionesServiceUrl;
    private final WebClient webClient;
    private final WebApiCallerService webApiCaller;

    public EntidadBeneficiariaApiService(
            @Value("${donaciones.service.url:http://localhost:8080/donaciones-service}") String donacionesServiceUrl,
            WebApiCallerService webApiCaller) {
        this.donacionesServiceUrl = donacionesServiceUrl;
        this.webClient = WebClient.builder().build();
        this.webApiCaller = webApiCaller;
    }

    // con WebApiCallerService para que viaje el token del admin
    public EntidadBeneficiariaDTO crear(EntidadBeneficiariaRequest request) {
        String url = donacionesServiceUrl + "/entidades-beneficiarias";
        log.info("Llamando a donaciones-service en: {}", url);
        return webApiCaller.post(url, request, EntidadBeneficiariaDTO.class);
    }

    public EntidadBeneficiariaDTO getById(Long id) {
        try {
            String url = donacionesServiceUrl + "/entidades-beneficiarias/" + id.toString();
            log.info("Llamando a donaciones-service en: {}", url);

            //llamada directa con WebClient
            EntidadBeneficiariaDTO response= webClient
                .get()
                .uri(url)
                .retrieve()
                .bodyToMono(EntidadBeneficiariaDTO.class)
                .block();

            //con WebApiCallerService (necesito token en sesion):
            // EntidadBeneficiaria response = webApiCaller.getList(url, EntidadBeneficiariaDTO.class);

            return response;
        } catch (Exception e) {
            log.error("Error al obtener entidad beneficiaria de {}: {}", donacionesServiceUrl, e.getMessage());
            return null;
        }
    }
    public List<NecesidadDTO> getNecesidadesByIdEntidad(Long idEntidad) {
        try {
            String url = donacionesServiceUrl + "/entidades-beneficiarias/" + idEntidad.toString() + "/necesidades";
            log.info("Llamando a donaciones-service en: {}", url);

            //llamada directa con WebClient
            List<NecesidadDTO> response= webClient
                .get()
                .uri(url)
                .retrieve()
                .bodyToFlux(NecesidadDTO.class)
                .collectList()
                .block();

            //con WebApiCallerService (necesito token en sesion):
            // EntidadBeneficiaria response = webApiCaller.getList(url, EntidadBeneficiariaDTO.class);

            return response;
        } catch (Exception e) {
            log.error("Error al obtener entidad beneficiaria de {}: {}", donacionesServiceUrl, e.getMessage());
            return null;
        }
    }
    public List<CategoriaResponseSinSubcategoria> getCategorias() {
        try {
            String url = donacionesServiceUrl + "/categorias?incluirSubcategorias=false" ;
            log.info("Llamando a donaciones-service en: {}", url);

            //llamada directa con WebClient
            List<CategoriaResponseSinSubcategoria> response= webClient
                .get()
                .uri(url)
                .retrieve()
                .bodyToFlux(CategoriaResponseSinSubcategoria.class)
                .collectList()
                .block();

            //con WebApiCallerService (necesito token en sesion):
            // EntidadBeneficiaria response = webApiCaller.getList(url, EntidadBeneficiariaDTO.class);

            return response;
        } catch (Exception e) {
            log.error("Error al obtener entidad beneficiaria de {}: {}", donacionesServiceUrl, e.getMessage());
            return null;
        }
    }
    public NecesidadDTO getNecesidadById(Long idEntidad){
        try {
            String url = donacionesServiceUrl + "/entidades-beneficiarias/" + "necesidades/" + idEntidad.toString();
            log.info("Llamando a donaciones-service en: {}", url);

            //llamada directa con WebClient
            NecesidadDTO response= webClient
                .get()
                .uri(url)
                .retrieve()
                .bodyToMono(NecesidadDTO.class)
                .block();

            //con WebApiCallerService (necesito token en sesion):
            // EntidadBeneficiaria response = webApiCaller.getList(url, EntidadBeneficiariaDTO.class);

            return response;
        } catch (Exception e) {
            log.error("Error al obtener entidad beneficiaria de {}: {}", donacionesServiceUrl, e.getMessage());
            return null;
        }
    }
    public List<SubcategoriaResponse> getSubcategorias(Long categoriaId) {
        try {
            String url = donacionesServiceUrl + "/subcategorias?categoriaId=" + categoriaId.toString();
            log.info("Llamando a donaciones-service en: {}", url);

            //llamada directa con WebClient
            List<SubcategoriaResponse> response= webClient
                .get()
                .uri(url)
                .retrieve()
                .bodyToFlux(SubcategoriaResponse.class)
                .collectList()
                .block();

            //con WebApiCallerService (necesito token en sesion):
            // EntidadBeneficiaria response = webApiCaller.getList(url, EntidadBeneficiariaDTO.class);

            return response;
        } catch (Exception e) {
            log.error("Error al obtener entidad beneficiaria de {}: {}", donacionesServiceUrl, e.getMessage());
            return null;
        }
    }
    public void crearNecesidad(Long entidadId, NecesidadRequest necesidad){
        try{
            String url = donacionesServiceUrl + "/entidades-beneficiarias/" + entidadId.toString() + "/necesidades";
            log.info("Llamando a donaciones-service en: {}", url);

            webClient.post().uri(url).bodyValue(necesidad).retrieve().toBodilessEntity().block();

        }
        catch (Exception e){
            log.info("Error" + e.getMessage());
        }
    }
    public List<DonacionResponse> getDonacionesByIdEntidad(Long idEntidad){
        try {
            String url = donacionesServiceUrl + "/entidades-beneficiarias/" + idEntidad.toString() + "/donaciones";
            log.info("Llamando a donaciones-service en: {}", url);

            //llamada directa con WebClient
            List<DonacionResponse> response= webClient
                .get()
                .uri(url)
                .retrieve()
                .bodyToFlux(DonacionResponse.class)
                .collectList()
                .block();

            //con WebApiCallerService (necesito token en sesion):
            // EntidadBeneficiaria response = webApiCaller.getList(url, EntidadBeneficiariaDTO.class);

            return response;
        } catch (Exception e) {
            log.error("Error al obtener entidad beneficiaria de {}: {}", donacionesServiceUrl, e.getMessage());
            return null;
        }
    }
}
