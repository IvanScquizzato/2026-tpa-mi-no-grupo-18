package ar.edu.utn.frba.dds.logistica.main.controllers;

import ar.edu.utn.frba.dds.common.security.Usuario;
import ar.edu.utn.frba.dds.logistica.main.dtos.camion.CamionRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.camion.CamionResponse;
import ar.edu.utn.frba.dds.logistica.main.exception.UnauthorizedException;
import ar.edu.utn.frba.dds.logistica.main.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.logistica.main.services.CamionService;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping({"/logistica-service/camiones", "/logisticaService/camiones"})
public class CamionController {
    private final CamionService camionService;

    public CamionController(CamionService camionService) {
        this.camionService = camionService;
    }

    @GetMapping({"", "/"})
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasAuthority('GESTIONAR_CAMIONES')")
    public List<CamionResponse> obtenerTodosLosCamiones() {
        return camionService.listarTodos();
    }

    @GetMapping({"/{id}", "/{id}/"})
    public CamionResponse buscarPorId(@PathVariable String id) {
        return camionService.buscarPorId(id);
    }

    @GetMapping({"/usuario/{idUsuario}", "/usuario/{idUsuario}/"})
    @PreAuthorize("hasRole('CAMIONERO') and hasAuthority('VER_MI_CAMION')")
    public CamionResponse buscarPorIdUsuario(@PathVariable Long idUsuario, Authentication authentication) {
        if(!Objects.equals(((Usuario) authentication.getPrincipal()).idUsuarioAuth(), idUsuario)){
            log.warn("[Flujo Error 1] [Security] Camionero idUsuarioAuth={} intentó acceder al camión de otro usuario (idUsuario={}).",
                    ((Usuario) authentication.getPrincipal()).idUsuarioAuth(), idUsuario);
            throw new UnauthorizedException("Un camionero solo puede acceder a su camion");
        }
        return camionService.buscarPorIdUsuario(idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró camión asignado al usuario ID: " + idUsuario));
    }

    @PostMapping({"", "/"})
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasAuthority('GESTIONAR_CAMIONES')")
    public CamionResponse agregarCamion(@RequestBody CamionRequest request) {
        log.info("[Flujo 5] Solicitud POST /camiones recibida: patente='{}', capacidadKg={}, volumen={}, chofer='{}'.",
                request.getPatente(), request.getCapacidadEnKg(), request.getVolumen(), request.getNombreChofer());
        return camionService.agregarCamion(request);
    }

    @PatchMapping({"/{id}/chofer", "/{id}/chofer/"})
    public CamionResponse modificarChofer(@PathVariable String id, @RequestBody String nuevoChofer) {
        return camionService.modificarChofer(id, nuevoChofer);
    }

    @PatchMapping({"/{id}/estado", "/{id}/estado/"})
    @PreAuthorize("hasRole('CAMIONERO') and hasAuthority('MODIFICAR_ESTADO_CAMION')")
    public CamionResponse modificarEstado(@PathVariable String id, @RequestParam(required = false, defaultValue = "false") Boolean estaEnDeposito, Authentication authentication) {
        long inicioMs = System.currentTimeMillis();
        log.info("[Flujo 5] Solicitud PATCH /camiones/{}/estado recibida: estaEnDeposito={}.", id, estaEnDeposito);
        camionService.validarUsuarioDeCamion(((Usuario)authentication.getPrincipal()).idUsuarioAuth(), id);
        CamionResponse resp = camionService.modificarEstado(id, estaEnDeposito);
        log.info("[Flujo 5] Endpoint PATCH /camiones/{}/estado completado en {} ms (estaEnDeposito={}).",
                id, System.currentTimeMillis() - inicioMs, resp.getEstaEnDeposito());
        return resp;
    }

    @PatchMapping({"/{id}/iniciar-viaje", "/{id}/iniciar-viaje/"})
    @PreAuthorize("hasRole('CAMIONERO') and hasAuthority('INICIAR_VIAJE')")
    public CamionResponse iniciarViaje(@PathVariable String id, Authentication authentication) {
        long inicioMs = System.currentTimeMillis();
        log.info("[Flujo 5] Solicitud PATCH /camiones/{}/iniciar-viaje recibida.", id);
        camionService.validarUsuarioDeCamion(((Usuario)authentication.getPrincipal()).idUsuarioAuth(), id);
        CamionResponse resp = camionService.iniciarViaje(id);
        log.info("[Flujo 5] Endpoint PATCH /camiones/{}/iniciar-viaje completado en {} ms.",
                id, System.currentTimeMillis() - inicioMs);
        return resp;
    }

    @DeleteMapping({"/{id}", "/{id}/"})
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasAuthority('GESTIONAR_CAMIONES')")
    public void eliminarCamion(@PathVariable String id) {
        camionService.eliminarCamion(id);
    }
}
