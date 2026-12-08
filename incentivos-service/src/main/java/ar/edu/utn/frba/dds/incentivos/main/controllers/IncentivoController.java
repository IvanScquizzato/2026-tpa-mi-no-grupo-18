package ar.edu.utn.frba.dds.incentivos.main.controllers;

import ar.edu.utn.frba.dds.common.security.Usuario;
import ar.edu.utn.frba.dds.incentivos.main.dtos.EstadoGeneralResponse;
import ar.edu.utn.frba.dds.incentivos.main.dtos.InsigniaResponse;
import ar.edu.utn.frba.dds.incentivos.main.dtos.MetricasUsuarioResponse;
import ar.edu.utn.frba.dds.incentivos.main.dtos.MisionResponse;
import ar.edu.utn.frba.dds.incentivos.main.exceptions.UnauthorizedException;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionCompletada;
import ar.edu.utn.frba.dds.incentivos.main.services.DonanteService;
import ar.edu.utn.frba.dds.incentivos.main.services.IncentivoService;
import java.time.YearMonth;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/incentivos")
public class IncentivoController {
    private final IncentivoService incentivoService;
    private final DonanteService donanteService;

    public IncentivoController(IncentivoService incentivoService, DonanteService donanteService) {
        this.incentivoService = incentivoService;
        this.donanteService = donanteService;
    }

    @GetMapping("/{id}/metricas")
    @PreAuthorize("hasRole('DONANTE') and hasAuthority('VER_MIS_DONACIONES')")
    public MetricasUsuarioResponse getMetricasDeActividad(
            @PathVariable Long id,
            // Fecha límite para realizar las métricas mensuales
            @RequestParam(name = "fechaLimite", required = false) String fechaLimite,
            // Comparar entre dos meses
            @RequestParam(name = "mesInicio", required = false) String mesInicio,
            @RequestParam(name = "mesFin", required = false) String mesFin,
            Authentication authentication) throws InterruptedException {
        long inicioMs = System.currentTimeMillis();
        if (!donanteService.validarUsuarioDeDonante(id, getIdUsuarioAuth(authentication))) {
            log.warn("[Flujo 8] [Flujo Error 1] Acceso denegado en GET /incentivos/{}/metricas para usuarioAuthId={}.",
                    id, getIdUsuarioAuth(authentication));
            throw new UnauthorizedException("Un donante puede ver solo sus metricas");
        }
        log.info("[Flujo 8] Solicitud GET /incentivos/{}/metricas recibida (fechaLimite={}, mesInicio={}, mesFin={}).",
                id, fechaLimite, mesInicio, mesFin);
        YearMonth fechaParseada = fechaLimite != null ? YearMonth.parse(fechaLimite) : null;
        YearMonth mesInicioParseado = mesInicio != null ? YearMonth.parse(mesInicio) : null;
        YearMonth mesFinParseado = mesFin != null ? YearMonth.parse(mesFin) : null;
        MetricasUsuarioResponse response = this.incentivoService.getMetricasUsuario(id, fechaParseada, mesInicioParseado, mesFinParseado);
        log.info("[Flujo 8] Endpoint GET /incentivos/{}/metricas completado en {} ms: totalDonaciones={}, organizacionesAyudadas={}, posicionRanking={}.",
                id, System.currentTimeMillis() - inicioMs,
                response.totalHistoricoDonaciones(), response.organizacionesQueAyudo(), response.posicionRanking());
        return response;
    }

    @GetMapping("{id}/estadoGeneral")
    @PreAuthorize("hasRole('DONANTE') and hasAuthority('VER_MIS_INCENTIVOS')")
    public EstadoGeneralResponse getEstadoGeneralSistema(@PathVariable Long id, Authentication authentication) {
        if (!donanteService.validarUsuarioDeDonante(id, getIdUsuarioAuth(authentication))) {
            throw new UnauthorizedException("Un donante puede ver solo sus incentivos");
        }
        return incentivoService.getEstadoGeneral(id);
    }

    @GetMapping("/{id}/misiones")
    @PreAuthorize("hasRole('DONANTE') and hasAuthority('VER_MIS_INCENTIVOS')")
    public List<MisionResponse> getMisionesCompletadasParaDonante(@PathVariable Long id, Authentication authentication) {
        long inicioMs = System.currentTimeMillis();
        if (!donanteService.validarUsuarioDeDonante(id, getIdUsuarioAuth(authentication))){
            log.warn("[Flujo 8] [Flujo Error 1] Acceso denegado en GET /incentivos/{}/misiones para usuarioAuthId={}.",
                    id, getIdUsuarioAuth(authentication));
            throw new UnauthorizedException("Un donante puede ver solo sus incentivos");
        }

        List<MisionCompletada> misiones = this.incentivoService.getMisionesCompletadasPorDonante(id);
        log.info("[Flujo 8] Endpoint GET /incentivos/{}/misiones completado: {} misiones completadas en {} ms.",
                id, misiones.size(), System.currentTimeMillis() - inicioMs);
        return misiones.stream().map(MisionResponse::from).toList();
    }

    @GetMapping("/{id}/insignias")
    @PreAuthorize("hasRole('DONANTE') and hasAuthority('VER_MIS_INCENTIVOS')")
    public List<InsigniaResponse> getInsigniasDonante(@PathVariable Long id, Authentication authentication) {
        long inicioMs = System.currentTimeMillis();
        if (!donanteService.validarUsuarioDeDonante(id, getIdUsuarioAuth(authentication))){
            log.warn("[Flujo 8] [Flujo Error 1] Acceso denegado en GET /incentivos/{}/insignias para usuarioAuthId={}.",
                    id, getIdUsuarioAuth(authentication));
            throw new UnauthorizedException("Un donante puede ver solo sus incentivos");
        }

        List<InsigniaResponse> insignias = this.incentivoService.getInsigniasConPublicacion(id);
        log.info("[Flujo 8] Endpoint GET /incentivos/{}/insignias completado: {} insignias obtenidas en {} ms.",
                id, insignias.size(), System.currentTimeMillis() - inicioMs);
        return insignias;
    }

    private Long getIdUsuarioAuth(Authentication authentication){
        return ((Usuario) authentication.getPrincipal()).idUsuarioAuth();
    }

}
