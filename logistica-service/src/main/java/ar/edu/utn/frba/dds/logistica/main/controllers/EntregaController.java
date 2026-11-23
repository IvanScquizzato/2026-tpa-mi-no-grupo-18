package ar.edu.utn.frba.dds.logistica.main.controllers;

import ar.edu.utn.frba.dds.common.security.Usuario;
import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.ActualizarEstadoEntregaRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.EntregaResponse;
import ar.edu.utn.frba.dds.logistica.main.services.CamionService;
import ar.edu.utn.frba.dds.logistica.main.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.dds.logistica.main.services.EntregaService;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/logistica-service/entregas")
public class EntregaController {
    private final EntregaService entregaService;
    private final CamionService camionService;
    private final EntidadBeneficiariaService entidadBeneficiariaService;
    public EntregaController(EntregaService entregaService, CamionService camionService, EntidadBeneficiariaService entidadBeneficiariaService) {
        this.entregaService = entregaService;
      this.camionService = camionService;
      this.entidadBeneficiariaService = entidadBeneficiariaService;
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR') or hasRole('DONACIONES_SERVICE') or (hasRole('CAMIONERO') and hasAuthority('CANCELAR_MI_ENTREGA')) or (hasRole('ENTIDAD_BENEFICIARIA') and hasAuthority('CONFIRMAR_RECEPCION_DE_DONACION_ASIGNADA'))")
    public EntregaResponse actualizarEstado(@PathVariable Long id, @RequestBody ActualizarEstadoEntregaRequest request, Authentication authentication) {
        long inicioMs = System.currentTimeMillis();
        String rol = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).filter(Objects::nonNull).filter(a->a.startsWith("ROLE_")).findFirst().map(a -> a.substring(5)).orElse("");
        Long idUsuarioAuth = authentication.getPrincipal() instanceof Usuario usuario ? usuario.idUsuarioAuth() : null;
        String nuevoEstado = request != null ? request.nuevoEstado() : null;
        String flujoTag = "EXITOSA".equalsIgnoreCase(nuevoEstado) ? "[Flujo 6]" : "[Flujo Error 3]";
        log.info("{} Solicitud PATCH /logistica-service/entregas/{}/estado recibida: rol={}, usuarioAuthId={}, nuevoEstado={}, observaciones='{}'.",
                flujoTag, id, rol, idUsuarioAuth, nuevoEstado, request != null ? request.observaciones() : null);
        if (rol.equals("CAMIONERO")) {
            camionService.validarSiCamionPuedeCancelarEntrega(idUsuarioAuth, id, request);
        }
        else if(rol.equals("ENTIDAD_BENEFICIARIA")){
            entidadBeneficiariaService.validarSiEntidadPuedeRecibirEntrega(idUsuarioAuth,id, request);
        }
        EntregaResponse response = entregaService.actualizarEstado(id, request);
        log.info("{} Endpoint PATCH /entregas/{}/estado completado en {} ms (estadoFinal={}).",
                flujoTag, id, System.currentTimeMillis() - inicioMs, response != null ? response.getEstadoActual() : null);
        return response;
    }

    @GetMapping("/pendientes")
    public List<EntregaResponse> listarPendientes() {
        return entregaService.listarPendientes();
    }

    @GetMapping("/{id}")
    public EntregaResponse buscarPorId(@PathVariable Long id) {
        return entregaService.buscarPorId(id);
    }
}
