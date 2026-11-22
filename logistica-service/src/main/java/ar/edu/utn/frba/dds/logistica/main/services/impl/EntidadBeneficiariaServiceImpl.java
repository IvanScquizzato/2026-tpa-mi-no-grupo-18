package ar.edu.utn.frba.dds.logistica.main.services.impl;

import ar.edu.utn.frba.dds.common.exceptions.BusinessException;
import ar.edu.utn.frba.dds.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.ActualizarEstadoEntregaRequest;
import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.EntregaResponse;
import ar.edu.utn.frba.dds.logistica.main.exception.UnauthorizedException;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.TipoDeEstadoEntrega;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.logistica.main.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.dds.logistica.main.services.EntregaService;
import java.util.HashSet;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final EntregaService entregaService;
  public EntidadBeneficiariaServiceImpl(EntidadBeneficiariaRepository entidadBeneficiariaRepository, EntregaService entregaService) {
    this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
    this.entregaService = entregaService;
  }

  @Override
  public void validarSiEntidadPuedeRecibirEntrega(Long idUsuarioAuth, Long idEntrega, ActualizarEstadoEntregaRequest request) {
    if(!request.nuevoEstado().equals(TipoDeEstadoEntrega.EXITOSA.toString())){
      log.warn("[Flujo Error 1] [Security] Entidad idUsuarioAuth={} intentó cambiar entregaId={} a estado no permitido '{}'.",
          idUsuarioAuth, idEntrega, request.nuevoEstado());
      throw new UnauthorizedException("La entidad solo puede marcar una entrega como exitosa");
    }
    EntregaResponse entrega = entregaService.buscarPorId(idEntrega);
    if(!entrega.getEstadoActual().equals(TipoDeEstadoEntrega.EN_CAMINO.toString())){
      log.warn("[Flujo Error 1] [Flujo Error 2] Entidad idUsuarioAuth={} intentó confirmar entregaId={} en estado actual '{}' (se requiere EN_CAMINO).",
          idUsuarioAuth, idEntrega, entrega.getEstadoActual());
      throw new UnauthorizedException("La entidad solo puede marcar como exitosa una entrega que está en camino");

    }
    EntidadBeneficiaria entidad = entidadBeneficiariaRepository.findByIdUsuario(idUsuarioAuth).orElseThrow(()->new ResourceNotFoundException("No se encontró la entidad beneficiaria"));
    if(!new HashSet<>(entidad.getDonacionesAsignadas().stream().map(Donacion::getId).toList()).containsAll(entrega.getDonacionesIds())){
      log.warn("[Flujo Error 1] [Security] Entidad idUsuarioAuth={} intentó confirmar recepción de entregaId={} ajena.",
          idUsuarioAuth, idEntrega);
      throw new UnauthorizedException("La entidad solo puede marcar como recibida una entrega suya");
    }

  }
}
