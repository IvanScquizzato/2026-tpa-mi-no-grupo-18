package ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.front_end_app.dto.CasoExitoDto;
import ar.edu.utn.frba.dds.front_end_app.dto.CategoriaResponseSinSubcategoria;
import ar.edu.utn.frba.dds.front_end_app.dto.DonacionResponseDonante;
import ar.edu.utn.frba.dds.front_end_app.dto.DonacionVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.EntidadesAyudadasResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.SubcategoriaRequest;
import ar.edu.utn.frba.dds.front_end_app.dto.SubcategoriaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.CambiarEstadoRequest;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonacionResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonacionResponseEntidad;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.SugerenciaMatchResponse;
import ar.edu.utn.frba.dds.front_end_app.exceptions.BackendNoDisponibleException;
import ar.edu.utn.frba.dds.front_end_app.exceptions.ValidationException;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.mapper.DonacionMapper;
import ar.edu.utn.frba.dds.front_end_app.services.internal.WebApiCallerService;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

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

    public List<DonacionResponseEntidad> obtenerTodasLasDonaciones() {
        try {
            String url = donacionesServiceUrl + "/donaciones";
            log.info("Obteniendo todas las donaciones en: {}", url);
            List<DonacionResponseEntidad> res = webApiCaller.getList(url, DonacionResponseEntidad.class);
            return res != null ? res : List.of();
        } catch (Exception e) {
            log.error("Error al obtener todas las donaciones: {}", e.getMessage());
            return List.of();
        }
    }
    public DonacionResponse obtenerDonacion(Long idDonacion){
        try {
            String url = donacionesServiceUrl + "/donaciones/" + idDonacion;
            log.info("Llamando a donaciones-service en: {}", url);

            return webApiCaller.get(url, DonacionResponse.class);
        } catch (Exception e) {
            log.error("Error al obtener donaciones de necesidad de {}: {}", donacionesServiceUrl, e.getMessage());
            return null;
        }
    }

    public List<DonacionResponseEntidad> getDonacionesByNecesidad(Long idNecesidad) {
        long inicioMs = System.currentTimeMillis();
        try {
            String url = donacionesServiceUrl + "/donaciones?idNecesidad=" + idNecesidad;
            log.debug("[Flujo 7] Consultando donaciones asignadas/entregadas para necesidadId={} en: {}", idNecesidad, url);

            List<DonacionResponseEntidad> res = webApiCaller.getList(url, DonacionResponseEntidad.class);
            List<DonacionResponseEntidad> lista = res != null ? res : List.of();
            log.debug("[Flujo 7] donaciones-service devolvió {} donación(es) asociadas a necesidadId={} en {} ms.",
                    lista.size(), idNecesidad, System.currentTimeMillis() - inicioMs);
            return lista;
        } catch (Exception e) {
            log.error("[Flujo 7] [Flujo Resiliencia] Error al obtener donaciones de necesidadId={} desde {} ({} ms): {}",
                    idNecesidad, donacionesServiceUrl, System.currentTimeMillis() - inicioMs, e.getMessage(), e);
            return List.of();
        }
    }

    public void marcarComoVencida(Long donacionId) {
        if (donacionId == null) {
            throw new IllegalArgumentException("El id de la donación no puede ser nulo");
        }
        CambiarEstadoRequest request = new CambiarEstadoRequest(
            "Marcada como vencida por el administrador",
            AppClock.now().toLocalDate(),
            "VENCIDO",
            "Administrador",
            null
        );
        String url = donacionesServiceUrl + "/donaciones/" + donacionId + "/estado";
        log.info("Marcando donación {} como vencida en: {}", donacionId, url);
        webApiCaller.patch(url, request, Void.class);
    }

    public void reingresarAlDeposito(Long donacionId) {
        if (donacionId == null) {
            throw new IllegalArgumentException("El id de la donación no puede ser nulo");
        }
        long inicioMs = System.currentTimeMillis();
        CambiarEstadoRequest request = new CambiarEstadoRequest(
            "Reingresada al depósito por el administrador tras entrega fallida",
            AppClock.now().toLocalDate(),
            "DEPOSITO",
            "Administrador",
            null
        );
        String url = donacionesServiceUrl + "/donaciones/" + donacionId + "/estado";
        log.info("[Flujo Error 3] Enviando PATCH de reingreso a DEPOSITO para donacionId={} en donaciones-service: url={}", donacionId, url);
        webApiCaller.patch(url, request, Void.class);
        log.debug("[Flujo Error 3] Reingreso a DEPOSITO confirmado por donaciones-service para donacionId={} en {} ms.",
                donacionId, System.currentTimeMillis() - inicioMs);
    }

    public List<SugerenciaMatchResponse> obtenerSugerenciasDeMatcheo() {
        long inicioMs = System.currentTimeMillis();
        try {
            String url = donacionesServiceUrl + "/donaciones/matcheador";
            log.info("[Flujo 4] Obteniendo sugerencias de matchmaking desde donaciones-service: {}", url);
            List<SugerenciaMatchResponse> res = webApiCaller.getList(url, SugerenciaMatchResponse.class);
            List<SugerenciaMatchResponse> lista = res != null ? res : List.of();
            log.debug("[Flujo 4] Sugerencias de matchmaking recibidas: {} registros en {} ms.",
                    lista.size(), System.currentTimeMillis() - inicioMs);
            return lista;
        } catch (Exception e) {
            log.error("[Flujo 4] Error al obtener sugerencias de matcheo: {}", e.getMessage(), e);
            return List.of();
        }
    }

    public void ejecutarMatcheo() {
        long inicioMs = System.currentTimeMillis();
        String url = donacionesServiceUrl + "/donaciones/matcheador/ejecutar";
        log.info("[Flujo 4] Enviando POST para ejecutar matchmaking a demanda en: {}", url);
        webApiCaller.post(url, Map.of(), Object.class);
        log.debug("[Flujo 4] Matchmaking a demanda respondido OK por donaciones-service en {} ms.",
                System.currentTimeMillis() - inicioMs);
    }

    public void seleccionarMatcheo(Long idMatcheo, Long idNecesidadRecibidora) {
        if (idMatcheo == null || idNecesidadRecibidora == null) {
            log.warn("[Flujo 4] Selección de matcheo rechazada en front-end-app: idMatcheo={} o idNecesidad={} nulo.",
                    idMatcheo, idNecesidadRecibidora);
            throw new IllegalArgumentException("Los IDs de matcheo y necesidad no pueden ser nulos");
        }
        long inicioMs = System.currentTimeMillis();
        String url = donacionesServiceUrl + "/donaciones/matcheador/" + idMatcheo + "/" + idNecesidadRecibidora;
        log.info("[Flujo 4] Enviando confirmación de asignación (POST) a donaciones-service: idMatcheo={}, idNecesidad={}, url={}",
                idMatcheo, idNecesidadRecibidora, url);
        webApiCaller.post(url, Map.of("nombre", "Administrador"), Void.class);
        log.debug("[Flujo 4] Confirmación de asignación respondida OK por donaciones-service (idMatcheo={}, idNecesidad={}) en {} ms.",
                idMatcheo, idNecesidadRecibidora, System.currentTimeMillis() - inicioMs);
    }

    public List<SubcategoriaResponse> obtenerSubcategorias() {
        try {
            String url = donacionesServiceUrl + "/subcategorias";
            log.info("Obteniendo todas las subcategorias en: {}", url);
            List<SubcategoriaResponse> res = webApiCaller.getList(url, SubcategoriaResponse.class);
            return res != null ? res : List.of();
        } catch (Exception e) {
            log.error("Error al obtener subcategorias: {}", e.getMessage());
            return List.of();
        }
    }

    public List<CategoriaResponseSinSubcategoria> obtenerCategorias() {
        try {
            String url = donacionesServiceUrl + "/categorias?incluirSubcategorias=false";
            log.info("Obteniendo todas las categorias en: {}", url);
            List<CategoriaResponseSinSubcategoria> res = webApiCaller.getList(url, CategoriaResponseSinSubcategoria.class);
            return res != null ? res : List.of();
        } catch (Exception e) {
            log.error("Error al obtener categorias: {}", e.getMessage());
            return List.of();
        }
    }

    public SubcategoriaResponse crearSubcategoria(SubcategoriaRequest request) {
        String url = donacionesServiceUrl + "/subcategorias";
        log.info("Creando subcategoria {} en: {}", request.nombre(), url);
        return webApiCaller.post(url, request, SubcategoriaResponse.class);
    }

    public void registrarDonacionEnDeposito(ar.edu.utn.frba.dds.front_end_app.dto.donante.CrearDonacionRequest request) {
        if (request == null || request.idDonante() == null) {
            log.warn("[Flujo 3] [Flujo Error 2] Intento de registrar donación sin donante especificado.");
            throw new IllegalArgumentException("El donante es obligatorio");
        }
        String url = donacionesServiceUrl + "/donaciones";
        int cantidadBienes = request.bienes() != null ? request.bienes().size() : 0;
        long inicioMs = System.currentTimeMillis();
        log.info("[Flujo 3] Enviando POST a donaciones-service para registrar donación en depósito: idDonante={}, bienes={}, url={}",
                request.idDonante(), cantidadBienes, url);
        try {
            webApiCaller.post(url, request, Object.class);
            log.debug("[Flujo 3] Respuesta OK de donaciones-service al registrar donación para idDonante={} en {} ms.",
                    request.idDonante(), System.currentTimeMillis() - inicioMs);
        } catch (RuntimeException e) {
            String mensajeNegocio = extraerMensajeDeError400(e);
            if (mensajeNegocio != null) {
                log.warn("[Flujo 3] [Flujo Error 2] donaciones-service rechazó el registro de donación (HTTP 400) para idDonante={}: {}",
                        request.idDonante(), mensajeNegocio);
                throw new IllegalArgumentException(mensajeNegocio, e);
            }
            log.error("[Flujo 3] Error inesperado al registrar donación en donaciones-service para idDonante={}: {}",
                    request.idDonante(), e.getMessage(), e);
            throw e;
        }
    }

    /**
     * WebApiCallerService envuelve los errores del backend y pierde el mensaje de negocio.
     * Si la causa es un 400 con el ErrorResponse del donaciones-service, devuelve su "message".
     */
    private String extraerMensajeDeError400(RuntimeException e) {
        if (!(e.getCause() instanceof WebClientResponseException respuesta)
            || respuesta.getStatusCode() != HttpStatus.BAD_REQUEST) {
            return null;
        }
        try {
            tools.jackson.databind.ObjectMapper mapper = new tools.jackson.databind.ObjectMapper();
            Map<String, Object> cuerpo = mapper.readValue(
                respuesta.getResponseBodyAsString(),
                new tools.jackson.core.type.TypeReference<Map<String, Object>>() {});
            Object mensaje = cuerpo.get("message");
            return mensaje != null && !mensaje.toString().isBlank() ? mensaje.toString() : null;
        } catch (Exception parseError) {
            log.warn("No se pudo leer el mensaje de error del backend: {}", parseError.getMessage());
            return null;
        }
    }

    public void registrarDonacionEnDeposito(Long idDonante, String descripcion, String nombreItem, Double cantidad, String estadoItem) {
        if (idDonante == null) {
            throw new IllegalArgumentException("Debe seleccionar un donante");
        }
        ar.edu.utn.frba.dds.front_end_app.dto.donante.BienRequest bien = new ar.edu.utn.frba.dds.front_end_app.dto.donante.BienRequest(
            nombreItem != null && !nombreItem.isBlank() ? nombreItem : "Bienes donados",
            descripcion,
            cantidad != null && cantidad > 0 ? cantidad : 1.0,
            "Unidad",
            null,
            estadoItem != null && !estadoItem.isBlank() ? estadoItem : "USADO",
            null,
            null
        );
        ar.edu.utn.frba.dds.front_end_app.dto.donante.CrearDonacionRequest request = new ar.edu.utn.frba.dds.front_end_app.dto.donante.CrearDonacionRequest(
            idDonante,
            descripcion,
            List.of(bien)
        );
        registrarDonacionEnDeposito(request);
    }

    public void registrarDonacionEnDeposito(Long idDonante, String descripcion, String bienesJson) {
        if (idDonante == null) {
            log.warn("[Flujo 3] [Flujo Error 2] Registro de donación rechazado en front-end-app: idDonante nulo.");
            throw new IllegalArgumentException("Debe seleccionar un donante");
        }
        List<ar.edu.utn.frba.dds.front_end_app.dto.donante.BienRequest> bienes = new java.util.ArrayList<>();
        if (bienesJson != null && !bienesJson.isBlank()) {
            try {
                tools.jackson.databind.ObjectMapper mapper = new tools.jackson.databind.ObjectMapper();
                bienes = mapper.readValue(bienesJson, new tools.jackson.core.type.TypeReference<List<ar.edu.utn.frba.dds.front_end_app.dto.donante.BienRequest>>() {});
                long conFoto = bienes.stream().filter(b -> b.urlFoto() != null && !b.urlFoto().isBlank()).count();
                log.debug("[Flujo 3] JSON de bienes deserializado para idDonante={}: {} bienes detectados ({} con foto adjunta).",
                        idDonante, bienes.size(), conFoto);
            } catch (Exception e) {
                log.error("[Flujo 3] Error al deserializar lista de bienes para idDonante={}: {}", idDonante, e.getMessage(), e);
                throw new IllegalArgumentException("Formato de bienes inválido: " + e.getMessage());
            }
        }
        if (bienes.isEmpty()) {
            log.warn("[Flujo 3] [Flujo Error 2] Registro rechazado en front-end-app para idDonante={}: lista de bienes vacía.", idDonante);
            throw new IllegalArgumentException("Debe ingresar al menos un bien a donar");
        }
        ValidationException validationException = new ValidationException("Errores de validacion");
        bienes.forEach(b ->{
            if(b.nombre() == null){
                validationException.addFieldError("Bien sin nombre: ", "El bien debe tener un nombre.");
            }
            if(b.cantidad() != null){
                if(b.cantidad()<=0){
                    validationException.addFieldError(b.nombre() + ": ", "La cantidad debe ser mayor a 0");
                }
            }
            else{
                validationException.addFieldError(b.nombre() + ": ", "El bien debe tener cantidad");
            }
            if(b.estado() == null || (!b.estado().equals("NUEVO") && !b.estado().equals("USADO"))){
                validationException.addFieldError(b.nombre() + ": ", "El estado del bien debe ser Nuevo o Usado.");
            }
            if(b.fechaVencimiento() != null && b.fechaVencimiento().isBefore(AppClock.now().toLocalDate())){
                log.warn("[Flujo 3] [Flujo Error 2] Bien perecedero vencido detectado en front-end-app: nombre='{}', fechaVencimiento={} (actual={}).",
                        b.nombre(), b.fechaVencimiento(), AppClock.now().toLocalDate());
                validationException.addFieldError(b.nombre() + ": ", "La fecha de vencimiento tiene que ser en el futuro.");
            }
            if(b.subcategoriaId() == null){
                validationException.addFieldError(b.nombre() + ": ", "La subcategoría es obligatoria");
            }

        });
        if(validationException.hasFieldErrors()){
            log.warn("[Flujo 3] [Flujo Error 2] Validación de bienes en front-end-app falló para idDonante={} con {} error(es): {}",
                    idDonante, validationException.getFieldErrors().size(), validationException.getFieldErrors());
            throw validationException;
        }
        ar.edu.utn.frba.dds.front_end_app.dto.donante.CrearDonacionRequest request = new ar.edu.utn.frba.dds.front_end_app.dto.donante.CrearDonacionRequest(idDonante, descripcion, bienes);
        registrarDonacionEnDeposito(request);
    }

    public void confirmarDonacion(Long donacionId, CambiarEstadoRequest request) {
        long inicioMs = System.currentTimeMillis();
        try {
            String url = donacionesServiceUrl + "/donaciones/" + donacionId.toString() + "/estado";
            boolean conFoto = request != null && request.fotoEntrega() != null && !request.fotoEntrega().isBlank();
            log.info("[Flujo 6] Enviando PATCH de confirmación de entrega a donaciones-service: donacionId={}, nuevoEstado={}, conFoto={}, url={}",
                    donacionId, request != null ? request.nuevoEstado() : null, conFoto, url);

            webApiCaller.patch(url, request, Void.class);
            log.debug("[Flujo 6] Confirmación de entrega aceptada por donaciones-service para donacionId={} en {} ms.",
                    donacionId, System.currentTimeMillis() - inicioMs);
        } catch (Exception e) {
            log.error("[Flujo 6] Error al confirmar entrega de donacionId={} en donaciones-service ({} ms): {}",
                    donacionId, System.currentTimeMillis() - inicioMs, e.getMessage(), e);
            throw new BackendNoDisponibleException("donaciones-service", e);
        }
    }

    public List<CasoExitoDto> obtenerCasosExito() {
        long inicioMs = System.currentTimeMillis();
        try {
            String url = donacionesServiceUrl + "/donaciones/casos-exito";
            log.debug("[Flujo 6] Consultando casos de éxito públicos en donaciones-service: url={}", url);
            org.springframework.web.reactive.function.client.ExchangeStrategies strategies =
                org.springframework.web.reactive.function.client.ExchangeStrategies.builder()
                    .codecs(codecs -> codecs.defaultCodecs().maxInMemorySize(50 * 1024 * 1024))
                    .build();
            List<CasoExitoDto> res = org.springframework.web.reactive.function.client.WebClient.builder()
                .exchangeStrategies(strategies)
                .build()
                .get()
                .uri(url)
                .retrieve()
                .bodyToFlux(CasoExitoDto.class)
                .collectList()
                .block();
            List<CasoExitoDto> resultado = res != null ? res : List.of();
            log.info("[Flujo 6] Casos de éxito recuperados desde donaciones-service: {} entregas confirmadas en {} ms.",
                    resultado.size(), System.currentTimeMillis() - inicioMs);
            return resultado;
        } catch (Exception e) {
            log.warn("[Flujo 6] [Flujo Resiliencia] No se pudieron cargar casos de éxito desde donaciones-service ({} ms, fallback a lista vacía): {}",
                    System.currentTimeMillis() - inicioMs, e.getMessage());
            return List.of();
        }
    }

    public List<DonacionVistaDto> obtenerPorDonante(Long donanteId) {
        try {
            String url = donacionesServiceUrl + "/donaciones/donante/" + donanteId;
            log.info("Llamando a donaciones-service en: {}", url);

            // Llamada delegada al servicio interceptor
            List<DonacionResponseDonante> response = webApiCaller.getList(url, DonacionResponseDonante.class);

            return DonacionMapper.aVista(response != null ? response : List.<DonacionResponseDonante>of());
        }
        catch (Exception e) {
            log.error("Error al obtener donaciones de {} para donante {}: {}", donacionesServiceUrl, donanteId, e.getMessage());
            throw new BackendNoDisponibleException("donaciones-service", e);
        }
    }

    public EntidadesAyudadasResponse contarEntidadesAyudadas(Long donanteId) {
        long inicioMs = System.currentTimeMillis();
        try {
            String url = donacionesServiceUrl + "/donaciones/donante/" + donanteId + "/entidades-ayudadas-este-mes";
            log.debug("[Flujo 8] Consultando métricas de entidades ayudadas este mes para donanteId={} en: {}", donanteId, url);

            // Llamada delegada al servicio interceptor
            EntidadesAyudadasResponse response = webApiCaller.get(url, EntidadesAyudadasResponse.class);

            if (response == null) {
                throw new IllegalStateException("Respuesta vacía del conteo de entidades ayudadas");
            }
            log.debug("[Flujo 8] Conteo de entidades ayudadas recibido para donanteId={}: cantidad={} en {} ms.",
                    donanteId, response.cantidad(), System.currentTimeMillis() - inicioMs);
            return response;
        } catch (BackendNoDisponibleException e) {
            throw e;
        } catch (Exception e) {
            log.error("[Flujo 8] [Flujo Resiliencia] Error al obtener conteo de entidades ayudadas de {} para donanteId={} ({} ms): {}",
                    donacionesServiceUrl, donanteId, System.currentTimeMillis() - inicioMs, e.getMessage(), e);
            throw new BackendNoDisponibleException("donaciones-service", e);
        }
    }
}
