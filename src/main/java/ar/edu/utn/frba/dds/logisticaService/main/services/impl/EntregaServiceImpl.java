package ar.edu.utn.frba.dds.logisticaService.main.services.impl;

import ar.edu.utn.frba.dds.donacionesService.main.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.entrega.RoutingResult;
import ar.edu.utn.frba.dds.logisticaService.main.dtos.entrega.EntregaResponse;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.entrega.Entrega;
import ar.edu.utn.frba.dds.logisticaService.main.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.logisticaService.main.services.EntregaService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

import ar.edu.utn.frba.dds.logisticaService.main.dtos.entrega.ActualizarEstadoEntregaRequest;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.entrega.EstadoEntrega;
import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.entrega.TipoDeEstadoEntrega;
import java.time.LocalDate;

@Service
public class EntregaServiceImpl implements EntregaService {
    private final EntregaRepository repository;

    public EntregaServiceImpl(EntregaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void procesarResultadoRouting(RoutingResult request) {
       return;
    }

    @Override
    public List<EntregaResponse> listarPendientes() {
        return repository.findPendientes().stream().map(this::mapearEntrega).collect(Collectors.toList());
    }

    @Override
    public EntregaResponse buscarPorId(Long id) {
        return repository.findById(id).map(this::mapearEntrega)
                .orElseThrow(() -> new ResourceNotFoundException("Entrega no encontrada con ID: " + id));
    }

    @Override
    public EntregaResponse actualizarEstado(Long id, ActualizarEstadoEntregaRequest request) {
        Entrega entrega = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entrega no encontrada con ID: " + id));

        TipoDeEstadoEntrega nuevoTipo = TipoDeEstadoEntrega.valueOf(request.nuevoEstado().toUpperCase());
        LocalDate fecha = request.fecha() != null ? request.fecha() : LocalDate.now();

        EstadoEntrega nuevoEstado = new EstadoEntrega(request.observaciones(), fecha, nuevoTipo);
        entrega.agregarEstado(nuevoEstado);

        if (nuevoTipo == TipoDeEstadoEntrega.EXITOSA) {
            entrega.setFueRecibidoPorLaEntidad(true);
        }

        repository.guardar(entrega);
        return mapearEntrega(entrega);
    }

    private EntregaResponse mapearEntrega(Entrega entrega) {
        String ultimoEstado = entrega.getEstadosEntrega().isEmpty() ? "SIN_ESTADO" : 
                             entrega.getEstadosEntrega().getLast().getTipoEstadoEntrega().toString();
        
        List<Long> donacionesIds = entrega.getDonacionesAEntregar().stream()
                .map(Donacion::getId).collect(Collectors.toList());

        return new EntregaResponse(
                entrega.getId(),
                entrega.getDireccionEntidad(),
                entrega.getLatitud(),
                entrega.getLongitud(),
                entrega.getFueRecibidoPorLaEntidad(),
                ultimoEstado,
                donacionesIds
        );
    }
}
