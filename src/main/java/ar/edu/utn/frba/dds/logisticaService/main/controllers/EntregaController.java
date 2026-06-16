package ar.edu.utn.frba.dds.logisticaService.main.controllers;

import ar.edu.utn.frba.dds.logisticaService.main.dtos.entrega.RoutingResult;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.entrega.EntregaResponse;
import ar.edu.utn.frba.dds.logisticaService.main.services.EntregaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/logistica-service/entregas")
public class EntregaController {
    private final EntregaService entregaService;

    public EntregaController(EntregaService entregaService) {
        this.entregaService = entregaService;
    }

    @PostMapping("/confirmar-rutas")
    public ResponseEntity<String> confirmarRutas(@RequestBody RoutingResult request) {
        entregaService.procesarResultadoRouting(request);
        return ResponseEntity.ok("Planificación de rutas procesada correctamente");
    }

    @GetMapping("/pendientes")
    public List<EntregaResponse> listarPendientes() {
        return entregaService.listarPendientes();
    }

    @GetMapping("/{id}")
    public EntregaResponse buscarPorId(@PathVariable Long id) {
        return entregaService.buscarPorId(id);
    }
}
