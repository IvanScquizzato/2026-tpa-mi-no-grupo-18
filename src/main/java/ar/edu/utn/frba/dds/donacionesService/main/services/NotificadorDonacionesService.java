package ar.edu.utn.frba.dds.donacionesService.main.services;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.Donante;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;

public interface NotificadorDonacionesService {
    void notificarInactividad(Donante donante);
    void notificarAsignacionEntidad(EntidadBeneficiaria entidad, Donacion donacion);
    void notificarAsignacionDonante(Donante donante, Donacion donacion, EntidadBeneficiaria entidad);
}
