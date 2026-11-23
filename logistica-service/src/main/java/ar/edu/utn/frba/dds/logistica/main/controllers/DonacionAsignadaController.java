package ar.edu.utn.frba.dds.logistica.main.controllers;

import ar.edu.utn.frba.dds.logistica.main.dtos.donacion.DonacionAsignadaRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dds.logistica.main.dtos.donacion.PesajeResponse;
import ar.edu.utn.frba.dds.logistica.main.dtos.donacion.PesajeDonacionRequest;
import ar.edu.utn.frba.dds.logistica.main.services.RecepcionDonacionService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/logistica-service/recepcion")
public class DonacionAsignadaController {
    private final RecepcionDonacionService service;

    public DonacionAsignadaController(RecepcionDonacionService service) {
        this.service = service;
    }

    @PostMapping("/asignacion")
    public ResponseEntity<String> recibirAsignacion(@RequestBody DonacionAsignadaRequest request) {
        long inicioMs = System.currentTimeMillis();
        log.info("[Flujo 4] [Logistica-Controller] POST /logistica-service/recepcion/asignacion recibido: idDonacion={}, subcat='{}', cantidad={}, entidad='{}', dir='{}'",
                request.getDonacionId(), request.getSubcategoria(), request.getCantidad(), request.getRazonSocialEntidad(), request.getDireccionEntidad());
        service.procesarAsignacion(request);
        log.info("[Flujo 4] [Logistica-Controller] Asignación procesada con éxito para idDonacion={} en {} ms",
                request.getDonacionId(), System.currentTimeMillis() - inicioMs);
        return ResponseEntity.ok("Donacion recibida y lista para planificar");
    }

    @PostMapping("/pesaje-donacion/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasAuthority('CARGAR_PESAJE')")
    public DonacionResponse cargarPesajeDonacion(@RequestBody PesajeDonacionRequest request, @PathVariable Long id){
        long inicioMs = System.currentTimeMillis();
        log.info("[Flujo 5] [Logistica-Controller] POST /logistica-service/recepcion/pesaje-donacion/{} recibido: peso={} kg, volumen={} m³",
                id, request.peso(), request.volumen());
        DonacionResponse response = service.cargarPesaje(request, id);
        log.info("[Flujo 5] [Logistica-Controller] Pesaje registrado con éxito para donacionId={} en {} ms",
                id, System.currentTimeMillis() - inicioMs);
        return response;
    }
    @GetMapping("/pesaje-donacion/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasAuthority('VER_PESAJE')")
    public PesajeResponse getPesajeDonacion(@PathVariable Long id){
        log.info("[Logistica-Controller] GET /logistica-service/recepcion/pesaje-donacion/{} ", id);
        PesajeResponse response = service.getPesaje(id);
        log.info("[Logistica-Controller] Pesaje obtenido con éxito para id={}", id);
        return response;
    }
    @GetMapping("/pesaje-donacion")
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasAuthority('VER_PESAJE')")
    public List<PesajeResponse> getPesajeDonacion(@RequestParam List<Long> ids){
        log.info("[Logistica-Controller] GET /logistica-service/recepcion/pesaje-donacion/?ids={} ", ids);
        List<PesajeResponse> response = service.getPesajes(ids);
        log.info("[Logistica-Controller] Pesaje obtenido con éxito para ids={}", ids);
        return response;
    }

}
