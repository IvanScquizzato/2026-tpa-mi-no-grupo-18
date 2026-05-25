package ar.edu.utn.frba.dds.donacionesService.main.controllers;


import ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes.DonanteCreateRequest;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes.DonanteResponse;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes.DonanteUpdateRequest;
import ar.edu.utn.frba.dds.donacionesService.main.infrastructure.IncentivosClient;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.Donante;
import ar.edu.utn.frba.dds.donacionesService.main.services.DonanteService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping ("/donanciones-service/donantes")
public class DonanteController {

  private final DonanteService donanteService;
  private final IncentivosClient incentivosClient;

  public DonanteController(DonanteService donanteService, IncentivosClient incentivosClient) {
    this.incentivosClient = incentivosClient;
    this.donanteService = donanteService;
  }

  @GetMapping("/")
  public List<DonanteResponse> obtenerTodosLosDonantes(){
    return this.donanteService.obtenerTodos();
  }

  @GetMapping("/{id}")
  public DonanteResponse obtenerDonantePodId(@PathVariable Long id){
    return this.donanteService.buscarPorId(id);
  }

  @PostMapping
  public DonanteResponse agregarDonante(@RequestBody DonanteCreateRequest donanteCreateRequest){
    DonanteResponse donante = this.donanteService.agregarDonante(donanteCreateRequest);
    this.incentivosClient.agregarDonante(donante);
    return donante;
  }

  @DeleteMapping("/{id}")
  public void eliminarDonante(@PathVariable Long id){
    this.donanteService.eliminarDonante(id);
  }

  @PutMapping("/{id}")
  public DonanteResponse actualizarDonante(@PathVariable Long id ,@RequestBody DonanteUpdateRequest donante){
    //TODO
    return null;
  }

}
