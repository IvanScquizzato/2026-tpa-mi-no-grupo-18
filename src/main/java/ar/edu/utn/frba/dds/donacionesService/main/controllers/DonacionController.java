package ar.edu.utn.frba.dds.donacionesService.main.controllers;


import ar.edu.utn.frba.dds.donacionesService.main.dtos.donacion.CambiarEstadoRequest;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.donacion.CrearDonacionRequest;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.donacion.DonacionResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/donanciones-service/donaciones")
public class DonacionController {

  @GetMapping("/")
  public List<DonacionResponse> obtenerTodasLasDonaciones(){
    return null;
  }

  @GetMapping("/donante/{idDonante}")
  public List<DonacionResponse> obtenerDonacionesDeUnDonante(@PathVariable Long idDonante) {
    return null;
  }

  @PostMapping
  public DonacionResponse crearDonacion(@RequestBody CrearDonacionRequest request) {
    return null;
  }

  @PutMapping("/{id}/estado")
  public DonacionResponse actualizarEstadoDonacion(@PathVariable Long id){
    return null;
  }

  @PatchMapping("/{id}/estado")
  public DonacionResponse actualizarEstadoDonacion(@PathVariable Long id, @RequestBody CambiarEstadoRequest request) {
    return null;
  }

  @DeleteMapping("/{id}")
  public void eliminarDonacion(@PathVariable Long id) {

  }

}
