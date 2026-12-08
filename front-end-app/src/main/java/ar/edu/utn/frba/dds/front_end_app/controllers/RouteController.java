package ar.edu.utn.frba.dds.front_end_app.controllers;

import ar.edu.utn.frba.dds.front_end_app.dto.rutas.RouteRequestDto;
import ar.edu.utn.frba.dds.front_end_app.dto.rutas.RouteResponseDto;
import ar.edu.utn.frba.dds.front_end_app.dto.rutas.TruckPositionDto;
import ar.edu.utn.frba.dds.front_end_app.services.rutas.OsrmService;
import ar.edu.utn.frba.dds.front_end_app.services.rutas.SimulationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rutas")
public class RouteController {

    private static final Logger log = LoggerFactory.getLogger(RouteController.class);
    private final OsrmService osrmService;
    private final SimulationService simulationService;

    public RouteController(OsrmService osrmService, SimulationService simulationService) {
        this.osrmService = osrmService;
        this.simulationService = simulationService;
    }

    @PostMapping("/calcular")
    public ResponseEntity<RouteResponseDto> calcularRuta(
            @RequestBody RouteRequestDto request,
            @RequestParam(defaultValue = "false") boolean iniciarSiActivo) {
        long inicioMs = System.currentTimeMillis();
        log.info("[Flujo 6] Solicitud POST /api/rutas/calcular: origen=({}, {}), destino=({}, {}), iniciarSiActivo={}.",
                request.getOrigenLat(), request.getOrigenLng(), request.getDestinoLat(), request.getDestinoLng(), iniciarSiActivo);
        RouteResponseDto response = osrmService.calcularRuta(
                request.getOrigenLat(),
                request.getOrigenLng(),
                request.getDestinoLat(),
                request.getDestinoLng()
        );

        if ("OK".equals(response.getStatus())) {
            response = simulationService.asegurarRutaCargada(response, iniciarSiActivo);
            log.info("[Flujo 6] Ruta calculada/sincronizada para mapa en vivo: status={}, rutaId={}, distanciaKm={}, duracionMin={}, tiempo={} ms.",
                    response.getStatus(), response.getRutaId(), response.getDistanciaKm(), response.getDuracionMin(),
                    System.currentTimeMillis() - inicioMs);
        } else {
            log.warn("[Flujo 6] Cálculo de ruta OSRM retornó status={} en {} ms.",
                    response.getStatus(), System.currentTimeMillis() - inicioMs);
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/posicion-actual")
    public ResponseEntity<TruckPositionDto> obtenerPosicionActual(
            @RequestParam(required = false) String camionId,
            @RequestParam(required = false) Double destinoLat,
            @RequestParam(required = false) Double destinoLng) {
        TruckPositionDto pos = simulationService.getPosicionActual(camionId, destinoLat, destinoLng);
        if (pos != null) {
            log.debug("[Flujo 6] Consulta GET /api/rutas/posicion-actual (camionId={}): estado={}, progreso={}%, enParada={}, parada='{}'.",
                    camionId, pos.getEstado(), pos.getPorcentaje(), pos.isEnParada(), pos.getNombreParadaActual());
        } else {
            log.debug("[Flujo 6] Consulta GET /api/rutas/posicion-actual (camionId={}): sin simulación activa (204).", camionId);
        }
        return pos != null ? ResponseEntity.ok(pos) : ResponseEntity.noContent().build();
    }
}
