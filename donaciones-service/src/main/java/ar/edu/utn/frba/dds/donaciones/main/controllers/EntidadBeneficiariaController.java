package ar.edu.utn.frba.dds.donaciones.main.controllers;

import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.DonanteResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.NecesidadDto;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.NecesidadRequest;
import ar.edu.utn.frba.dds.donaciones.main.services.EntidadBeneficiariaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("donaciones-service/entidades-beneficiarias")
public class EntidadBeneficiariaController {

  private final EntidadBeneficiariaService entidadBeneficiariaService;

  public EntidadBeneficiariaController(EntidadBeneficiariaService entidadBeneficiariaService) {
    this.entidadBeneficiariaService = entidadBeneficiariaService;
  }

  @GetMapping
  public List<EntidadBeneficiariaResponse> obtenerTodasLasEntidadesBeneficiarias(){
    return this.entidadBeneficiariaService.obtenerTodas();
  }
  @GetMapping("/usuario/{idUsuarioAuth}")
  public EntidadBeneficiariaResponse obtenerEntidadPorUsuarioAuth(@PathVariable Long idUsuarioAuth) {
    return this.entidadBeneficiariaService.buscarPorIdUsuarioAuth(idUsuarioAuth);
  }
  @GetMapping("/{id}")
  public EntidadBeneficiariaResponse obtenerEntidadPorId(@PathVariable Long id){
    return this.entidadBeneficiariaService.findById(id);
  }
  @GetMapping("/{id}/necesidades")
  public List<NecesidadDto> obtenerNecesidadesDeEntidad(@PathVariable Long id){
    return this.entidadBeneficiariaService.findNecesidadesByIdEntidad(id);
  }
  @GetMapping("/{id}/donaciones")
  public List<DonacionResponse> obtenerDonacionesAEntidad(@PathVariable Long id){
    return this.entidadBeneficiariaService.findDonacionesByIdEntidad(id);
  }
  @GetMapping("/necesidades/{id}")
  public NecesidadDto obtenerNecesidadPorId(@PathVariable Long id){
    return this.entidadBeneficiariaService.findNecesidadById(id);
  }
  @PutMapping("/{id}")
  public EntidadBeneficiariaResponse actualizarEntidadBeneficiaria(@PathVariable Long id, @RequestBody EntidadBeneficiariaRequest request){
    return this.entidadBeneficiariaService.actualizar(id, request);
  }

  @DeleteMapping("/{id}")
  public void eliminarEntidadBeneficiaria(@PathVariable Long id){
    this.entidadBeneficiariaService.eliminar(id);
  }

  @PostMapping
  public EntidadBeneficiariaResponse crearNuevaEntidadBeneficiaria(@RequestBody EntidadBeneficiariaRequest request){
    return this.entidadBeneficiariaService.crear(request);
  }

  @PostMapping("/{id}/necesidades")
  public void agregarNecesidad(@PathVariable Long id, @RequestBody NecesidadRequest request){
    System.out.println(request);
    this.entidadBeneficiariaService.agregarNecesidad(id, request);
  }

  @DeleteMapping("/{id}/necesidades/{idNecesidad}")
  public void eliminarNecesidad(@PathVariable Long id, @PathVariable Long idNecesidad){
    this.entidadBeneficiariaService.eliminarNecesidad(id, idNecesidad);
  }

}
