package ar.edu.utn.frba.dds.logistica.main.controllers;

import ar.edu.utn.frba.dds.logistica.main.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.logistica.main.dtos.camion.CamionRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.camion.CamionResponse;
import ar.edu.utn.frba.dds.logistica.main.services.CamionService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping({"/logistica-service/camiones", "/logisticaService/camiones"})
public class CamionController {
    private final CamionService camionService;

    public CamionController(CamionService camionService) {
        this.camionService = camionService;
    }

    @GetMapping({"", "/"})
    public List<CamionResponse> obtenerTodosLosCamiones() {
        return camionService.listarTodos();
    }

    @GetMapping({"/{id}", "/{id}/"})
    public CamionResponse buscarPorId(@PathVariable String id) {
        return camionService.buscarPorId(id);
    }

    @GetMapping({"/usuario/{idUsuario}", "/usuario/{idUsuario}/"})
    public CamionResponse buscarPorIdUsuario(@PathVariable Long idUsuario) {
        return camionService.buscarPorIdUsuario(idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró camión asignado al usuario ID: " + idUsuario));
    }

    @PostMapping({"", "/"})
    public CamionResponse agregarCamion(@RequestBody CamionRequest request) {
        return camionService.agregarCamion(request);
    }

    @PatchMapping({"/{id}/chofer", "/{id}/chofer/"})
    public CamionResponse modificarChofer(@PathVariable String id, @RequestBody String nuevoChofer) {
        return camionService.modificarChofer(id, nuevoChofer);
    }

    @PatchMapping({"/{id}/estado", "/{id}/estado/"})
    public CamionResponse modificarEstado(@PathVariable String id, @RequestParam(required = false, defaultValue = "false") Boolean estaEnDeposito) {
        return camionService.modificarEstado(id, estaEnDeposito);
    }

    @PatchMapping({"/{id}/iniciar-viaje", "/{id}/iniciar-viaje/"})
    public CamionResponse iniciarViaje(@PathVariable String id) {
        return camionService.iniciarViaje(id);
    }

    @DeleteMapping({"/{id}", "/{id}/"})
    public void eliminarCamion(@PathVariable String id) {
        camionService.eliminarCamion(id);
    }
}
