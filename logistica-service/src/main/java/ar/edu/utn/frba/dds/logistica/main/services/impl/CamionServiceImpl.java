package ar.edu.utn.frba.dds.logistica.main.services.impl;

import ar.edu.utn.frba.dds.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.logistica.main.dtos.camion.CamionRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.camion.CamionResponse;
import ar.edu.utn.frba.dds.logistica.main.dtos.transporte.ActualizarEstadoRutaRequest;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Camion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Ruta;
import ar.edu.utn.frba.dds.logistica.main.repositories.CamionRepository;
import ar.edu.utn.frba.dds.logistica.main.services.CamionService;
import ar.edu.utn.frba.dds.logistica.main.services.RutaService;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CamionServiceImpl implements CamionService {
    private final CamionRepository repository;
    private final RutaService rutaService;

    public CamionServiceImpl(CamionRepository repository, @Lazy RutaService rutaService) {
        this.repository = repository;
        this.rutaService = rutaService;
    }

    @Override
    public List<CamionResponse> listarTodos() {
        return repository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public CamionResponse buscarPorId(String id) {
        return repository.findById(id).map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Camión no encontrado con ID: " + id));
    }

    @Override
    public CamionResponse agregarCamion(CamionRequest request) {
        Camion camion = new Camion();
        camion.setPatente(request.getPatente());
        camion.setCapacidadEnKg(request.getCapacidadEnKg());
        camion.setVolumen(request.getVolumen());
        camion.setAltura(request.getAltura());
        camion.setNombreChofer(request.getNombreChofer());
        camion.setDireccion(request.getDireccion());
        camion.setLatitud(request.getLatitud());
        camion.setLongitud(request.getLongitud());
        camion.setEstaEnDeposito(true);

        repository.guardar(camion);
        return mapToResponse(camion);
    }

    @Override
    public CamionResponse modificarChofer(String id, String nuevoChofer) {
        Camion camion = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Camión no encontrado con ID: " + id));
        camion.setNombreChofer(nuevoChofer);
        repository.guardar(camion);
        return mapToResponse(camion);
    }

    @Override
    public CamionResponse modificarEstado(String id, Boolean estaEnDeposito) {
        Camion camion = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Camión no encontrado con ID: " + id));
        camion.setEstaEnDeposito(estaEnDeposito);
        repository.guardar(camion);
        return mapToResponse(camion);
    }

    @Override
    public CamionResponse iniciarViaje(String id) {
        Camion camion = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Camión no encontrado con ID: " + id));

        camion.setEstaEnDeposito(false);

        // Iniciar rutas asociadas al camión
        if (camion.getRutas() != null) {
            for (Ruta ruta : camion.getRutas()) {
                if (ruta != null && ruta.getId() != null) {
                    try {
                        rutaService.actualizarEstado(ruta.getId(), new ActualizarEstadoRutaRequest("VIAJE_COMENZADO", "Administrador"));
                    } catch (Exception e) {
                        // Si ya está iniciada o ocurre un error menor, continuar
                    }
                }
            }
        }

        repository.guardar(camion);
        return mapToResponse(camion);
    }

    @Override
    public void eliminarCamion(String id) {
        Camion camion = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Camión no encontrado con ID: " + id));

        // Validación 1: Corroborar que el camión no esté en viaje (debe estar en depósito)
        if (camion.getEstaEnDeposito() != null && !camion.getEstaEnDeposito()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se puede eliminar el camión porque se encuentra en viaje.");
        }

        // Validación 2: Corroborar que no tenga entregas asociadas
        boolean tieneEntregas = camion.getRutas() != null && camion.getRutas().stream()
                .anyMatch(ruta -> ruta != null && ruta.getParadas() != null && ruta.getParadas().stream()
                        .anyMatch(parada -> parada.getEntrega() != null));

        if (tieneEntregas) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se puede eliminar el camión porque tiene entregas asociadas.");
        }

        repository.eliminar(id);
    }

    private CamionResponse mapToResponse(Camion camion) {
        return new CamionResponse(
                camion.getId() != null ? camion.getId().toHexString() : null,
                camion.getPatente(),
                camion.getCapacidadEnKg(),
                camion.getVolumen(),
                camion.getAltura(),
                camion.getEstaEnDeposito(),
                camion.getNombreChofer(),
                camion.getDireccion(),
                camion.getLatitud(),
                camion.getLongitud()
        );
    }
}
