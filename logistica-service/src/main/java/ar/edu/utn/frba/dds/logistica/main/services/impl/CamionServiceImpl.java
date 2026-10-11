package ar.edu.utn.frba.dds.logistica.main.services.impl;

import ar.edu.utn.frba.dds.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.logistica.main.dtos.camion.CamionRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.camion.CamionResponse;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Camion;
import ar.edu.utn.frba.dds.logistica.main.repositories.CamionRepository;
import ar.edu.utn.frba.dds.logistica.main.services.CamionService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CamionServiceImpl implements CamionService {
    private final CamionRepository repository;

    public CamionServiceImpl(CamionRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<CamionResponse> listarTodos() {
        return repository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public CamionResponse buscarPorId(Long id) {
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
    public CamionResponse modificarChofer(Long id, String nuevoChofer) {
        Camion camion = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Camión no encontrado con ID: " + id));
        camion.setNombreChofer(nuevoChofer);
        repository.guardar(camion);
        return mapToResponse(camion);
    }

    @Override
    public CamionResponse modificarEstado(Long id, Boolean estaEnDeposito) {
        Camion camion = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Camión no encontrado con ID: " + id));
        camion.setEstaEnDeposito(estaEnDeposito);
        repository.guardar(camion);
        return mapToResponse(camion);
    }

    @Override
    public void eliminarCamion(Long id) {
        buscarPorId(id); // Para validar que exista
        repository.eliminar(id);
    }

    private CamionResponse mapToResponse(Camion camion) {
        return new CamionResponse(
                camion.getId(),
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
