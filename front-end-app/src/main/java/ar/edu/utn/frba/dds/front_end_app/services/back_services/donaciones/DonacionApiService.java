package ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones;

import ar.edu.utn.frba.dds.front_end_app.dto.donante.CambiarEstadoRequest;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonacionResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.NecesidadDTO;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.NecesidadRequest;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class DonacionApiService {

    private static final Logger log = LoggerFactory.getLogger(DonacionApiService.class);
    private final String donacionesServiceUrl;
    private final WebClient webClient;

    public DonacionApiService(
            @Value("${donaciones.service.url:http://localhost:8080/donaciones-service}") String donacionesServiceUrl) {
        this.donacionesServiceUrl = donacionesServiceUrl;
        this.webClient = WebClient.builder().build();
    }

    public List<DonacionResponse> getDonacionesByNecesidad  (Long idNecesidad) {
        try {
            String url = donacionesServiceUrl + "/donaciones" + "?idNecesidad=" + idNecesidad;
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
    public void confirmarDonacion(Long donacionId, CambiarEstadoRequest request){
        try{
            String url = donacionesServiceUrl + "/donaciones/" + donacionId.toString() + "/estado";
            log.info("Llamando a donaciones-service en: {}", url);

            webClient.patch().uri(url).bodyValue(request).retrieve().toBodilessEntity().block();

        }
        catch (Exception e){
            log.info("Error" + e.getMessage());
        }
    }
}
