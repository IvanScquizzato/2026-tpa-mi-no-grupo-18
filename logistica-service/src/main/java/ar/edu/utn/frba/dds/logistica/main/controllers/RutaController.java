package ar.edu.utn.frba.dds.logistica.main.controllers;

import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.RoutingResult;
import ar.edu.utn.frba.dds.logistica.main.dtos.transporte.ActualizarEstadoRutaRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.transporte.RutaResponse;
import ar.edu.utn.frba.dds.logistica.main.services.RutaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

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

    @PatchMapping("{id}/iniciar-ruta")
    public RutaResponse iniciarRuta(@PathVariable Long id, @RequestBody ActualizarEstadoRutaRequest request) {
        if (id == null || id == 0) {
            throw new IllegalArgumentException("El id no puede ser nulo o cero");
        }

        if (Objects.equals(request.responsableDelCambio(), "null")) {
            throw new IllegalArgumentException("El inicio de ruta debe tener un responsable del cambio de estado de la ruta");
        }
        ActualizarEstadoRutaRequest dto = new ActualizarEstadoRutaRequest("VIAJE_COMENZADO", request.responsableDelCambio());
        return service.actualizarEstado(id, dto);
    }
}
