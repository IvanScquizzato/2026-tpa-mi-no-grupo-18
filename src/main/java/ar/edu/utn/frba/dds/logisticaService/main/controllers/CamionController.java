package ar.edu.utn.frba.dds.logisticaService.main.controllers;

import ar.edu.utn.frba.dds.logisticaService.main.dtos.camion.CamionRequest;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.camion.CamionResponse;
import ar.edu.utn.frba.dds.logisticaService.main.services.CamionService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/logistica-service/camiones")
public class CamionController {
    private final CamionService camionService;

    public CamionController(CamionService camionService) {
        this.camionService = camionService;
    }

    @GetMapping
    public List<CamionResponse> obtenerTodosLosCamiones() {
        return camionService.listarTodos();
    }

    @GetMapping("/{id}")
    public CamionResponse buscarPorId(@PathVariable Long id) {
        return camionService.buscarPorId(id);
    }

    @PostMapping
    public CamionResponse agregarCamion(@RequestBody CamionRequest request) {
        return camionService.agregarCamion(request);
    }

    @PatchMapping("/{id}/chofer")
    public CamionResponse modificarChofer(@PathVariable Long id, @RequestBody String nuevoChofer) {
        return camionService.modificarChofer(id, nuevoChofer);
    }

    @DeleteMapping("/{id}")
    public void eliminarCamion(@PathVariable Long id) {
        camionService.eliminarCamion(id);
    }
}
