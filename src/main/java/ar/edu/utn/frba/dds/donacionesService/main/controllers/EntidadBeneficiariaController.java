package ar.edu.utn.frba.dds.donacionesService.main.controllers;

import ar.edu.utn.frba.dds.donacionesService.main.dtos.entidadBeneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("donaciones-service/entidades-beneficiarias")
public class EntidadBeneficiariaController {

  @GetMapping
  public List<EntidadBeneficiariaResponse> obtenerTodasLasEntidadesBeneficiarias(){
    return null;
  }

  @GetMapping("/{id}")
  public EntidadBeneficiariaResponse obtenerEntidadPorId(@PathVariable Long id){
    return null;
  }

  @PutMapping("/{id}")
  public  EntidadBeneficiariaResponse actualizarEntidadBeneficiaria(@PathVariable Long id, @RequestBody EntidadBeneficiariaRequest entidad){
    return null;
  }

  @DeleteMapping("/{id}")
  public EntidadBeneficiariaResponse eliminarEntidadBeneficiaria(@PathVariable Long id){
    return null;
  }

  @PostMapping
  public EntidadBeneficiariaResponse crearNuevaEntidadBeneficiaria(@RequestBody EntidadBeneficiariaRequest entidad){
    return null;
  }

}
