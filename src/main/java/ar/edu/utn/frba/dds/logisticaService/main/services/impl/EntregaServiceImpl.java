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
        return repository.findPendientes().stream().map(e -> mapearEntrega(e, "Entidad Beneficiaria")).collect(Collectors.toList());
    }

    @Override
    public EntregaResponse buscarPorId(Long id) {
        return repository.findById(id).map(e -> mapearEntrega(e, "Entidad Beneficiaria"))
                .orElseThrow(() -> new ResourceNotFoundException("Entrega no encontrada con ID: " + id));
    }

    private EntregaResponse mapearEntrega(Entrega entrega, String razonSocial) {
        String ultimoEstado = entrega.getEstadosEntrega().isEmpty() ? "SIN_ESTADO" : 
                             entrega.getEstadosEntrega().getLast().getTipoEstadoEntrega().toString();
        
        List<Long> donacionesIds = entrega.getDonacionesAEntregar().stream()
                .map(Donacion::getId).collect(Collectors.toList());

        return new EntregaResponse(
                entrega.getId(),
                razonSocial,
                entrega.getDireccionEntidad(),
                entrega.getLatitud(),
                entrega.getLongitud(),
                entrega.getFueRecibidoPorLaEntidad(),
                ultimoEstado,
                donacionesIds
        );
    }
}
