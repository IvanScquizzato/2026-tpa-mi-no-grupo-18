package ar.edu.utn.frba.dds.donaciones.main.controllers;

import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.NecesidadDto;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.NecesidadRequest;
import ar.edu.utn.frba.dds.donaciones.main.services.EntidadBeneficiariaService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("donaciones-service/entidades-beneficiarias")
public class EntidadBeneficiariaController {

    private final EntidadBeneficiariaService entidadBeneficiariaService;

    public EntidadBeneficiariaController(EntidadBeneficiariaService entidadBeneficiariaService) {
        this.entidadBeneficiariaService = entidadBeneficiariaService;
    }

  @GetMapping
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('VER_TODAS_LAS_ENTIDADES_BENEFICIARIAS') or hasAnyRole('DONANTE')")
  public List<EntidadBeneficiariaResponse> obtenerTodasLasEntidadesBeneficiarias(
      @RequestParam(required = false) String busqueda,
      @RequestParam(required = false) String nombre,
      @RequestParam(required = false) String ubicacion,
      @RequestParam(required = false) String tipo
  ){
    return this.entidadBeneficiariaService.buscarConFiltros(busqueda, nombre, ubicacion, tipo);
  }

  @GetMapping("/usuario/{idUsuarioAuth}")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('VER_TODAS_LAS_ENTIDADES_BENEFICIARIAS') " +
      "or @validadorDeAutorizacion.puedeObtenerEntidadPorUsuario(#idUsuarioAuth, authentication)")
  public EntidadBeneficiariaResponse obtenerEntidadPorUsuarioAuth(@PathVariable Long idUsuarioAuth) {
    return this.entidadBeneficiariaService.buscarPorIdUsuarioAuth(idUsuarioAuth);
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('VER_TODAS_LAS_ENTIDADES_BENEFICIARIAS') " +
  "or @validadorDeAutorizacion.puedeVerEntidad(#id, authentication)")
  public EntidadBeneficiariaResponse obtenerEntidadPorId(@PathVariable Long id){
    return this.entidadBeneficiariaService.findById(id);
  }

  @GetMapping("/{id}/necesidades")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('VER_NECESIDADES') " +
  "or @validadorDeAutorizacion.puedeVerNecesidadesDeEntidad(#id, authentication)")
  public List<NecesidadDto> obtenerNecesidadesDeEntidad(@PathVariable Long id){
    long inicioMs = System.currentTimeMillis();
    log.info("[Flujo 2] [Flujo 7] Solicitud GET /entidades-beneficiarias/{}/necesidades recibida.", id);
    List<NecesidadDto> resultado = this.entidadBeneficiariaService.findNecesidadesByIdEntidad(id);
    log.debug("[Flujo 2] [Flujo 7] Endpoint GET /entidades-beneficiarias/{}/necesidades completado: {} necesidades en {} ms.",
        id, resultado != null ? resultado.size() : 0, System.currentTimeMillis() - inicioMs);
    return resultado;
  }

  @GetMapping("/{id}/donaciones")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('VER_TODAS_LAS_DONACIONES') " +
  "or @validadorDeAutorizacion.puedeVerDonacionesAEntidad(#id, authentication)")
  public List<DonacionResponse> obtenerDonacionesAEntidad(@PathVariable Long id){
    return this.entidadBeneficiariaService.findDonacionesByIdEntidad(id);
  }
  @GetMapping("/necesidades/{id}")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('VER_NECESIDADES') " +
  "or @validadorDeAutorizacion.puedeVerNecesidad(#id, authentication)")
  public NecesidadDto obtenerNecesidadPorId(@PathVariable Long id){
    long inicioMs = System.currentTimeMillis();
    log.info("[Flujo 2] [Flujo 7] Solicitud GET /entidades-beneficiarias/necesidades/{} recibida.", id);
    NecesidadDto resultado = this.entidadBeneficiariaService.findNecesidadById(id);
    log.debug("[Flujo 2] [Flujo 7] Endpoint GET /entidades-beneficiarias/necesidades/{} completado en {} ms (satisfecha={}).",
        id, System.currentTimeMillis() - inicioMs,
        resultado != null && resultado.cobertura() != null ? resultado.cobertura().satisfecha() : null);
    return resultado;
  }
  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('ACTUALIZAR_ENTIDAD_BENEFICIARIA') " +
  "or @validadorDeAutorizacion.puedeActualizarEntidad(#id,#request, authentication)")
  public EntidadBeneficiariaResponse actualizarEntidadBeneficiaria(@PathVariable Long id, @RequestBody EntidadBeneficiariaRequest request){
    return this.entidadBeneficiariaService.actualizar(id, request);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('ELIMINAR_ENTIDAD_BENEFICIARIA')")
  public void eliminarEntidadBeneficiaria(@PathVariable Long id){
    this.entidadBeneficiariaService.eliminar(id);
  }

  @PostMapping
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('CREAR_ENTIDAD_BENEFICIARIA')")
  public EntidadBeneficiariaResponse crearNuevaEntidadBeneficiaria(@RequestBody EntidadBeneficiariaRequest request){
    return this.entidadBeneficiariaService.crear(request);
  }

  @PostMapping("/{id}/necesidades")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('CREAR_NECESIDADES') " +
      "or @validadorDeAutorizacion.puedeCrearNecesidad(#id,#request, authentication)")
  public void agregarNecesidad(@PathVariable Long id, @RequestBody NecesidadRequest request){
    long inicioMs = System.currentTimeMillis();
    log.info("[Flujo 2] Solicitud POST /entidades-beneficiarias/{}/necesidades recibida: tipo={}, subcategoriaId={}, cantidad={}, periodo={}.",
        id,
        request != null ? request.tipoNecesidad() : null,
        request != null ? request.subcategoriaId() : null,
        request != null ? request.cantidad() : null,
        request != null ? request.periodo() : null);
    this.entidadBeneficiariaService.agregarNecesidad(id, request);
    long duracionMs = System.currentTimeMillis() - inicioMs;
    log.debug("[Flujo 2] Endpoint POST /entidades-beneficiarias/{}/necesidades finalizado en {} ms.", id, duracionMs);
  }

  @DeleteMapping("/{id}/necesidades/{idNecesidad}")
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('ELIMINAR_NECESIDADES')")
  public void eliminarNecesidad(@PathVariable Long id, @PathVariable Long idNecesidad){
    this.entidadBeneficiariaService.eliminarNecesidad(id, idNecesidad);
  }
}
