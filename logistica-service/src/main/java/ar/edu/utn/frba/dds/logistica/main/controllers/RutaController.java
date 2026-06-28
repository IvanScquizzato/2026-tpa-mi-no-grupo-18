package ar.edu.utn.frba.dds.logistica.main.controllers;

import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.RoutingResult;
import ar.edu.utn.frba.dds.logistica.main.dtos.transporte.ActualizarEstadoRutaRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.transporte.RutaResponse;
import ar.edu.utn.frba.dds.logistica.main.services.RutaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/logistica-service/rutas")
public class RutaController {
    private final RutaService service;

    public RutaController(RutaService service) {
        this.service = service;
    }

    @PostMapping("/confirmar")
    public ResponseEntity<String> confirmarRutas(@RequestBody RoutingResult request) {
        service.procesarResultadoRouting(request);
        return ResponseEntity.ok("Planificación de rutas procesada correctamente");
    }

    @GetMapping
    public List<RutaResponse> obtenerTodas() {
        return service.obtenerTodas();
    }

    @GetMapping("/{id}")
    public RutaResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PatchMapping("/{id}/estado")
    public RutaResponse actualizarEstado(@PathVariable Long id, @RequestBody ActualizarEstadoRutaRequest request) {
        return service.actualizarEstado(id, request);
    }
}
