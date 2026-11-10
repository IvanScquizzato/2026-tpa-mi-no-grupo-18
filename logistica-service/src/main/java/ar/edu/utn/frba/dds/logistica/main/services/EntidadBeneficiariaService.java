package ar.edu.utn.frba.dds.logistica.main.services;

import ar.edu.utn.frba.dds.logistica.main.dtos.entrega.ActualizarEstadoEntregaRequest;

public interface EntidadBeneficiariaService {
  void validarSiEntidadPuedeRecibirEntrega(Long idUsuarioAuth, Long idEntrega, ActualizarEstadoEntregaRequest request);

}
