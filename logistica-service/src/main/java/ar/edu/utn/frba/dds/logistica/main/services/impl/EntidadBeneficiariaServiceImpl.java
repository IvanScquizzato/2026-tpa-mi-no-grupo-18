package ar.edu.utn.frba.dds.logistica.main.services.impl;

import ar.edu.utn.frba.dds.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.ActualizarEstadoEntregaRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.EntregaResponse;
import ar.edu.utn.frba.dds.logistica.main.exception.UnauthorizedException;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.TipoDeEstadoEntrega;
import ar.edu.utn.frba.dds.logistica.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.logistica.main.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.dds.logistica.main.services.EntregaService;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final EntregaService entregaService;
  private final EntregaRepository entregaRepository;
  private final DonacionRepository donacionRepository;

  public EntidadBeneficiariaServiceImpl(
      EntidadBeneficiariaRepository entidadBeneficiariaRepository,
      EntregaService entregaService,
      EntregaRepository entregaRepository,
      DonacionRepository donacionRepository) {
    this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
    this.entregaService = entregaService;
    this.entregaRepository = entregaRepository;
    this.donacionRepository = donacionRepository;
  }

  @Override
  public void validarSiEntidadPuedeRecibirEntrega(Long idUsuarioAuth, Long idEntrega, ActualizarEstadoEntregaRequest request) {
    if (!request.nuevoEstado().equals(TipoDeEstadoEntrega.EXITOSA.toString())) {
      log.warn("[Flujo Error 1] [Security] Entidad idUsuarioAuth={} intentó cambiar entregaId={} a estado no permitido '{}'.",
          idUsuarioAuth, idEntrega, request.nuevoEstado());
      throw new UnauthorizedException("La entidad solo puede marcar una entrega como exitosa");
    }
    EntregaResponse entrega = entregaService.buscarPorId(idEntrega);
    if (TipoDeEstadoEntrega.EXITOSA.toString().equals(entrega.getEstadoActual())) {
      return;
    }
    if (!entrega.getEstadoActual().equals(TipoDeEstadoEntrega.EN_CAMINO.toString())
        && !entrega.getEstadoActual().equals(TipoDeEstadoEntrega.PENDIENTE.toString())) {
      log.warn("[Flujo Error 1] [Flujo Error 2] Entidad idUsuarioAuth={} intentó confirmar entregaId={} en estado actual '{}' (se requiere EN_CAMINO o PENDIENTE).",
          idUsuarioAuth, idEntrega, entrega.getEstadoActual());
      throw new UnauthorizedException("La entidad solo puede marcar como exitosa una entrega que está en camino");
    }

    Optional<EntidadBeneficiaria> entidadOpt = entidadBeneficiariaRepository.findByIdUsuario(idUsuarioAuth);
    if (entidadOpt.isEmpty() && idUsuarioAuth != null) {
      Entrega entregaEntity = entregaRepository.findById(idEntrega).orElse(null);
      if (entregaEntity != null && entregaEntity.getRazonSocialEntidadBeneficiaria() != null) {
        String razon = entregaEntity.getRazonSocialEntidadBeneficiaria().trim();
        entidadOpt = entidadBeneficiariaRepository.findAll().stream()
            .filter(e -> e.getRazonSocial() != null && e.getRazonSocial().trim().equalsIgnoreCase(razon))
            .findFirst();
        entidadOpt.ifPresent(e -> {
          e.setIdUsuario(idUsuarioAuth);
          entidadBeneficiariaRepository.guardar(e);
        });
      }
    }

    EntidadBeneficiaria entidad = entidadOpt
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró la entidad beneficiaria"));

    Entrega entregaEntity = entregaRepository.findById(idEntrega).orElse(null);
    if (entregaEntity != null && entregaEntity.getRazonSocialEntidadBeneficiaria() != null
        && entidad.getRazonSocial() != null
        && entregaEntity.getRazonSocialEntidadBeneficiaria().trim().equalsIgnoreCase(entidad.getRazonSocial().trim())) {
      return;
    }

    if (entrega.getDonacionesIds() != null && !entrega.getDonacionesIds().isEmpty()) {
      boolean coincidePorDonacion = entrega.getDonacionesIds().stream()
          .map(donacionRepository::findById)
          .filter(Optional::isPresent)
          .map(Optional::get)
          .anyMatch(d -> Objects.equals(d.getEntidadId(), entidad.getId())
              || Objects.equals(d.getEntidadId(), entidad.getIdEntidadDonacionesService()));
      if (coincidePorDonacion) {
        return;
      }
    }

    Set<Long> asignadasIds = new HashSet<>();
    if (entidad.getDonacionesAsignadas() != null) {
      for (Donacion d : entidad.getDonacionesAsignadas()) {
        if (d != null && d.getId() != null) {
          asignadasIds.add(d.getId());
        }
      }
    }
    if (entrega.getDonacionesIds() == null || !asignadasIds.containsAll(entrega.getDonacionesIds())) {
      log.warn("[Flujo Error 1] [Security] Entidad idUsuarioAuth={} intentó confirmar recepción de entregaId={} ajena.",
          idUsuarioAuth, idEntrega);
      throw new UnauthorizedException("La entidad solo puede marcar como recibida una entrega suya");
    }
  }
}
