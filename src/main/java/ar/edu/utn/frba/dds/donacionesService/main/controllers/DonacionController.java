package ar.edu.utn.frba.dds.donacionesService.main.controllers;


import ar.edu.utn.frba.dds.donacionesService.main.dtos.AdministradorRequest;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.donacion.CambiarEstadoRequest;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.donacion.CrearDonacionRequest;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.sugerenciaMatch.SugerenciaMatchResponse;
import ar.edu.utn.frba.dds.donacionesService.main.services.DonacionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donanciones-service/donaciones")
public class DonacionController {

  private final DonacionService donacionService;

  public DonacionController(DonacionService donacionService) {
    this.donacionService = donacionService;
  }

  @GetMapping("/")
  public List<DonacionResponse> obtenerTodasLasDonaciones(){
    return donacionService.obtenerTodas();
  }

  @GetMapping("/donante/{idDonante}")
  public List<DonacionResponse> obtenerDonacionesDeUnDonante(@PathVariable Long idDonante) {
    return donacionService.obtenerDonaciones(idDonante);
  }

  @PostMapping
  public List<DonacionResponse> crearDonacion(@RequestBody CrearDonacionRequest request) {
    return donacionService.crearDonacion(request);
  }

  @PatchMapping("/{id}/estado")
  public DonacionResponse actualizarEstadoDonacion(@PathVariable Long id, @RequestBody CambiarEstadoRequest request) {
    return this.donacionService.actualizarEstado(id, request);
  }

  @DeleteMapping("/{id}")
  public void eliminarDonacion(@PathVariable Long id) {
    this.donacionService.eliminarDonacion(id);
  }

  @GetMapping("/matcheador")
  public List<SugerenciaMatchResponse> mostrarResultadoDeSeleccion(){
    return this.donacionService.sugerenciaDeMatcheoDeDonacion();
  }

  @PostMapping("/matcheador/{idMatcheo}/{idNecesidadRecibidora}")
  public void seleccionarEntidadParaDonacion(@PathVariable Long idMatcheo, @PathVariable Long idNecesidadRecibidora, @RequestBody AdministradorRequest request){
    this.donacionService.seleccionarNecesidad(idMatcheo, idNecesidadRecibidora, request);
  }

}
