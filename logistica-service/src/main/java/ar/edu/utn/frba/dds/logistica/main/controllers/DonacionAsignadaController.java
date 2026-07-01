package ar.edu.utn.frba.dds.logistica.main.controllers;

import ar.edu.utn.frba.dds.logistica.main.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dds.logistica.main.dtos.donacion.DonacionAsignadaRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.donacion.PesajeDonacionRequest;
import ar.edu.utn.frba.dds.logistica.main.services.RecepcionDonacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/logistica-service/recepcion")
public class DonacionAsignadaController {
    private final RecepcionDonacionService service;

    public DonacionAsignadaController(RecepcionDonacionService service) {
        this.service = service;
    }

    @PostMapping("/asignacion")
    public ResponseEntity<String> recibirAsignacion(@RequestBody DonacionAsignadaRequest request) {
        // TODO: Crear aquí/asociar la cola del broker de mensajería para recibir las donaciones asignadas
        service.procesarAsignacion(request);
        return ResponseEntity.ok("Donacion recibida y lista para planificar");
    }

    @PostMapping("/pesaje-donacion/{id}")
    public DonacionResponse cargarPesajeDonacion(@RequestBody PesajeDonacionRequest request, @PathVariable Long id){
        return service.cargarPesaje(request, id);
    }
}
