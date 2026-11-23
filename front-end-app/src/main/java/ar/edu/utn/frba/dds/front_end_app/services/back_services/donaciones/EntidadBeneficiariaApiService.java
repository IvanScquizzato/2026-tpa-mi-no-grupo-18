package ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones;

import ar.edu.utn.frba.dds.front_end_app.dto.CategoriaResponseSinSubcategoria;
import ar.edu.utn.frba.dds.front_end_app.dto.DireccionDto;
import ar.edu.utn.frba.dds.front_end_app.dto.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.EntidadDetalleVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.EntidadVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.NecesidadVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.SubcategoriaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonacionResponseEntidad;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.NecesidadDTO;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.NecesidadRequest;
import ar.edu.utn.frba.dds.front_end_app.exceptions.BackendNoDisponibleException;
import ar.edu.utn.frba.dds.front_end_app.exceptions.NotFoundException;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.mapper.EntidadDetalleMapper;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.mapper.EntidadVistaMapper;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.mapper.NecesidadVistaMapper;
import ar.edu.utn.frba.dds.front_end_app.services.internal.WebApiCallerService;
import java.net.URI;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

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

    public EntidadBeneficiariaDTO crear(EntidadBeneficiariaRequest request) {
        String url = donacionesServiceUrl + "/entidades-beneficiarias";
        log.info("Llamando a donaciones-service en: {}", url);
        return webApiCallerService.post(url, request, EntidadBeneficiariaDTO.class);
    }

    public EntidadBeneficiariaDTO getById(Long id) {
        return webApiCallerService.get(donacionesServiceUrl + "/entidades-beneficiarias/" + id.toString(), EntidadBeneficiariaDTO.class);
    }

    public List<NecesidadVistaDto> getNecesidadesByIdEntidad(Long idEntidad) {
        long inicioMs = System.currentTimeMillis();
        String url = donacionesServiceUrl + "/entidades-beneficiarias/" + idEntidad.toString() + "/necesidades";
        log.debug("[Flujo 2] [Flujo 7] Consultando necesidades y cobertura de entidadId={} en donaciones-service ({}).", idEntidad, url);
        try {
            List<NecesidadDTO> response = webApiCallerService.getList(url, NecesidadDTO.class);
            List<NecesidadVistaDto> vista = NecesidadVistaMapper.aVista(response);
            log.debug("[Flujo 2] [Flujo 7] donaciones-service devolvió {} necesidades para entidadId={} en {} ms.",
                    vista.size(), idEntidad, System.currentTimeMillis() - inicioMs);
            return vista;
        } catch (Exception e) {
            log.error("[Flujo 2] [Flujo 7] Error al consultar necesidades de entidadId={} en {} ({} ms): {}",
                    idEntidad, url, System.currentTimeMillis() - inicioMs, e.getMessage(), e);
            throw e;
        }
    }

    public List<CategoriaResponseSinSubcategoria> getCategorias() {
        String url = donacionesServiceUrl + "/categorias?incluirSubcategorias=false";
        log.debug("[Flujo 2] Obteniendo categorías desde donaciones-service ({}).", url);
        return webApiCallerService.getList(url, CategoriaResponseSinSubcategoria.class);
    }

    public NecesidadVistaDto getNecesidadById(Long idEntidad) {
        long inicioMs = System.currentTimeMillis();
        String url = donacionesServiceUrl + "/entidades-beneficiarias/necesidades/" + idEntidad.toString();
        log.debug("[Flujo 2] [Flujo 7] Consultando detalle y cobertura de necesidadId={} en donaciones-service ({}).", idEntidad, url);
        try {
            NecesidadDTO response = webApiCallerService.get(url, NecesidadDTO.class);
            NecesidadVistaDto vista = NecesidadVistaMapper.aVista(response);
            log.debug("[Flujo 2] [Flujo 7] Detalle de necesidadId={} obtenido en {} ms (cobertura={}%, satisfecha={}).",
                    idEntidad, System.currentTimeMillis() - inicioMs,
                    vista != null && vista.cobertura() != null ? vista.cobertura().porcentaje() : null,
                    vista != null && vista.cobertura() != null ? vista.cobertura().satisfecha() : null);
            return vista;
        } catch (Exception e) {
            log.error("[Flujo 2] [Flujo 7] Error al consultar detalle de necesidadId={} en {} ({} ms): {}",
                    idEntidad, url, System.currentTimeMillis() - inicioMs, e.getMessage(), e);
            throw e;
        }
    }

    public List<SubcategoriaResponse> getSubcategorias(Long categoriaId) {
        String url = donacionesServiceUrl + "/subcategorias?categoriaId=" + categoriaId.toString();
        log.debug("[Flujo 2] Obteniendo subcategorías de categoriaId={} en {}.", categoriaId, url);
        return webApiCallerService.getList(url, SubcategoriaResponse.class);
    }

    public void crearNecesidad(Long entidadId, NecesidadRequest necesidad) {
        String url = donacionesServiceUrl + "/entidades-beneficiarias/" + entidadId.toString() + "/necesidades";
        long inicioMs = System.currentTimeMillis();
        log.info("[Flujo 2] Enviando nueva necesidad ({}) de entidadId={} a donaciones-service en {}.",
            necesidad.getTipoNecesidad(), entidadId, url);
        try {
            webApiCallerService.post(url, necesidad, Void.class);
            long duracionMs = System.currentTimeMillis() - inicioMs;
            log.debug("[Flujo 2] donaciones-service confirmó creación de necesidad para entidadId={} en {} ms.",
                entidadId, duracionMs);
        } catch (Exception e) {
            long duracionMs = System.currentTimeMillis() - inicioMs;
            log.error("[Flujo 2] Error al crear necesidad para entidadId={} en {} ({} ms): {}",
                entidadId, url, duracionMs, e.getMessage(), e);
            throw e;
        }
    }

    public List<DonacionResponseEntidad> getDonacionesByIdEntidad(Long idEntidad) {
        return webApiCallerService.getList(donacionesServiceUrl + "/entidades-beneficiarias/" + idEntidad.toString() + "/donaciones", DonacionResponseEntidad.class);
    }

    public EntidadBeneficiariaDTO obtenerPorIdUsuarioAuth(Long idUsuarioAuth) {
        if (idUsuarioAuth == null) {
            return null;
        }
        return webApiCallerService.get(donacionesServiceUrl + "/entidades-beneficiarias/usuario/" + idUsuarioAuth, EntidadBeneficiariaDTO.class);
    }

    public List<EntidadVistaDto> obtenerTodas() {
        return obtenerConFiltros(null, null);
    }

    /**
     * Lista con filtros opcionales. Valores blank se omiten (no filtran).
     */
    public List<EntidadVistaDto> obtenerConFiltros(String busqueda, String tipo) {
        try {
            URI uri = construirUrl(donacionesServiceUrl, busqueda, tipo);
            log.info("Llamando a donaciones-service en: {}", uri);

            // Llamada delegada al servicio interceptor
            List<EntidadBeneficiariaResponse> response = webApiCallerService.getList(uri, EntidadBeneficiariaResponse.class);

            return EntidadVistaMapper.aVista(response != null ? response : List.of());
        } catch (Exception e) {
            log.error("[Flujo Resiliencia] donaciones-service no disponible al consultar entidades beneficiarias ({}): {}",
                    donacionesServiceUrl, e.getMessage());
            throw new BackendNoDisponibleException("donaciones-service", e);
        }
    }

    /** Construye la URL con query params; blank = ausente (no filtra). */
    static URI construirUrl(String base, String busqueda, String tipo) {
        UriComponentsBuilder builder =
            UriComponentsBuilder.fromUriString(base + "/entidades-beneficiarias");
        if (busqueda != null && !busqueda.isBlank()) {
            builder.queryParam("busqueda", busqueda);
        }
        if (tipo != null && !tipo.isBlank()) {
            builder.queryParam("tipo", tipo);
        }
        return builder.build().encode().toUri();
    }

    public EntidadDetalleVistaDto obtenerPorId(Long id) {
        try {
            String url = donacionesServiceUrl + "/entidades-beneficiarias/" + id;
            log.info("Llamando a donaciones-service en: {}", url);

            // Llamada delegada al servicio interceptor
            EntidadBeneficiariaResponse response = webApiCallerService.get(url, EntidadBeneficiariaResponse.class);

            if (response == null) {
                throw new BackendNoDisponibleException("donaciones-service",
                    new IllegalStateException("respuesta vacia de " + url));
            }
            return EntidadDetalleMapper.aVista(response);
        } catch (NotFoundException e) {
            // El webApiCaller lanza NotFoundException genérica ante un 404. La re-lanzamos con el mensaje custom.
            throw new NotFoundException("entidad beneficiaria", String.valueOf(id));
        } catch (Exception e) {
            log.error("[Flujo Resiliencia] donaciones-service no disponible al consultar entidadId={} ({}): {}",
                    id, donacionesServiceUrl, e.getMessage());
            throw new BackendNoDisponibleException("donaciones-service", e);
        }
    }

    public DireccionDto obtenerDireccionPorNombreEntidad(String razonSocial) {
        if (razonSocial == null || razonSocial.isBlank()) {
            return null;
        }
        try {
            URI uri = construirUrl(donacionesServiceUrl, razonSocial.trim(), null);
            List<EntidadBeneficiariaResponse> response = webApiCallerService.getList(uri, EntidadBeneficiariaResponse.class);
            if (response != null) {
                for (EntidadBeneficiariaResponse ent : response) {
                    if (ent.razonSocial() != null && ent.razonSocial().equalsIgnoreCase(razonSocial.trim()) && ent.direccion() != null) {
                        return ent.direccion();
                    }
                }
                for (EntidadBeneficiariaResponse ent : response) {
                    if (ent.direccion() != null) {
                        return ent.direccion();
                    }
                }
            }
        } catch (Exception e) {
            log.warn("No se pudo obtener direccion para entidad '{}': {}", razonSocial, e.getMessage());
        }
        return null;
    }
}