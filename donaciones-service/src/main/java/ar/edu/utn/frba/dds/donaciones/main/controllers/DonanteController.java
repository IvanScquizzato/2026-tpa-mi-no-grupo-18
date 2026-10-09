package ar.edu.utn.frba.dds.donaciones.main.controllers;


import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.DonanteCreateRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.DonanteResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.DonanteUpdateRequest;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.IncentivosClient;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.main.services.DonanteService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donaciones-service/donantes")
public class DonanteController {

  private final DonanteService donanteService;
  private final IncentivosClient incentivosClient;

  public DonanteController(DonanteService donanteService, IncentivosClient incentivosClient) {
    this.incentivosClient = incentivosClient;
    this.donanteService = donanteService;
  }

  @GetMapping
  public List<DonanteResponse> obtenerTodosLosDonantes(){
    return this.donanteService.obtenerTodos();
  }
  @GetMapping("/todosIncluyendoInactivos")
  public List<DonanteResponse> obtenerTodosIncluyendoInactivos(
          @RequestParam(required = false) String buscar,
          @RequestParam(required = false) String tipo,
          @RequestParam(required = false) String estado){
    return this.donanteService.obtenerTodosIncluyendoInactivos(buscar, tipo, estado);
  }


  @GetMapping("/{id}")
  public DonanteResponse obtenerDonantePodId(@PathVariable Long id){
    return this.donanteService.buscarPorId(id);
  }

  @GetMapping("/usuario/{idUsuarioAuth}")
  public DonanteResponse obtenerDonantePorUsuarioAuth(@PathVariable Long idUsuarioAuth) {
    return this.donanteService.buscarPorIdUsuarioAuth(idUsuarioAuth);
  }

  @PostMapping
  public DonanteResponse agregarDonante(@RequestBody DonanteCreateRequest donanteCreateRequest){
    return this.donanteService.agregarDonante(donanteCreateRequest);
  }

  @DeleteMapping("/{id}")
  public void eliminarDonante(@PathVariable Long id){
    this.donanteService.eliminarDonante(id);
  }

  @PatchMapping("/{id}/baja")
  public void darDeBajaDonante(@PathVariable Long id){
    this.donanteService.darDeBajaDonante(id);
  }

  @PatchMapping("/{id}/alta")
  public void darDeAltaDonante(@PathVariable Long id){
    this.donanteService.darDeAltaDonante(id);
  }

  @PutMapping("/{id}")
  public DonanteResponse actualizarDonante(@PathVariable Long id ,@RequestBody DonanteUpdateRequest donante){
    //TODO
    return null;
  }

}


