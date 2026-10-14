package ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones;

import ar.edu.utn.frba.dds.front_end_app.dto.donante.CambiarEstadoRequest;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonacionResponse;
import ar.edu.utn.frba.dds.front_end_app.services.internal.WebApiCallerService;
import java.util.List;
import ar.edu.utn.frba.dds.front_end_app.dto.CrearDonacionRequest;
import ar.edu.utn.frba.dds.front_end_app.dto.DonacionVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.EntidadesAyudadasResponse;
import ar.edu.utn.frba.dds.front_end_app.exceptions.BackendNoDisponibleException;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.mapper.DonacionMapper;
import ar.edu.utn.frba.dds.front_end_app.services.internal.WebApiCallerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;

@Service
public class DonacionApiService {

    private static final Logger log = LoggerFactory.getLogger(DonacionApiService.class);
    private final String donacionesServiceUrl;
    private final WebApiCallerService webApiCaller;

    public DonacionApiService(
            @Value("${donaciones.service.url:http://localhost:8080/donaciones-service}") String donacionesServiceUrl,
            WebApiCallerService webApiCaller) {
        this.donacionesServiceUrl = donacionesServiceUrl;
        this.webApiCaller = webApiCaller;
    }

    public List<DonacionResponse> getDonacionesByNecesidad(Long idNecesidad) {
        try {
            String url = donacionesServiceUrl + "/donaciones?idNecesidad=" + idNecesidad;
            log.info("Llamando a donaciones-service en: {}", url);

            return webApiCaller.getList(url, DonacionResponse.class);
        } catch (Exception e) {
            log.error("Error al obtener donaciones de necesidad de {}: {}", donacionesServiceUrl, e.getMessage());
            return null;
        }
    }

    public void confirmarDonacion(Long donacionId, CambiarEstadoRequest request) {
        try {
            String url = donacionesServiceUrl + "/donaciones/" + donacionId.toString() + "/estado";
            log.info("Llamando a donaciones-service en: {}", url);

            webApiCaller.patch(url, request, Void.class);
        } catch (Exception e) {
            log.error("Error al confirmar donacion: {}", e.getMessage());
        }
        this.webClient = WebClient.builder().build();
        // this.webApiCaller = webApiCaller;
    }

    public List<DonacionVistaDto> obtenerPorDonante(Long donanteId) {
        try {
            String url = donacionesServiceUrl + "/donaciones/donante/" + donanteId;
            log.info("Llamando a donaciones-service en: {}", url);

            //llamada directa con WebClient (swap a WebApiCallerService.getList cuando exista token en sesion)
            List<DonacionResponse> response = webClient
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToFlux(DonacionResponse.class)
                    .collectList()
                    .timeout(Duration.ofSeconds(5))
                    .block();

            //con WebApiCallerService (necesito token en sesion):
            // List<DonacionResponse> response = webApiCaller.getList(url, DonacionResponse.class);

            return DonacionMapper.aVista(response != null ? response : List.of());
        } catch (Exception e) {
            log.error("Error al obtener donaciones de {} para donante {}: {}", donacionesServiceUrl, donanteId, e.getMessage());
            throw new BackendNoDisponibleException("donaciones-service", e);
        }
    }

    public void crear(CrearDonacionRequest request) {
        try {
            String url = donacionesServiceUrl + "/donaciones";
            log.info("Creando donacion en: {} para donante {}", url, request.idDonante());

            webClient
                    .post()
                    .uri(url)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .timeout(Duration.ofSeconds(5))
                    .block();
        } catch (BackendNoDisponibleException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error al crear donacion en {}: {}", donacionesServiceUrl, e.getMessage());
            throw new BackendNoDisponibleException("donaciones-service", e);
        }
    }

    public EntidadesAyudadasResponse contarEntidadesAyudadas(Long donanteId) {
        try {
            String url = donacionesServiceUrl + "/donaciones/donante/" + donanteId + "/entidades-ayudadas-este-mes";
            log.info("Llamando a donaciones-service en: {}", url);

            EntidadesAyudadasResponse response = webClient
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(EntidadesAyudadasResponse.class)
                    .timeout(Duration.ofSeconds(5))
                    .block();

            if (response == null) {
                throw new IllegalStateException("Respuesta vacía del conteo de entidades ayudadas");
            }
            return response;
        } catch (BackendNoDisponibleException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error al obtener conteo de entidades ayudadas de {} para donante {}: {}", donacionesServiceUrl, donanteId, e.getMessage());
            throw new BackendNoDisponibleException("donaciones-service", e);
        }
    }
}
