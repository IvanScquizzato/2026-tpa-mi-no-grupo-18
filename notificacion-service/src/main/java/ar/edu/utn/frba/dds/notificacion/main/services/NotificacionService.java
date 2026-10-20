package ar.edu.utn.frba.dds.notificacion.main.services;

import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.destinatario.TipoDestinatario;
import ar.edu.utn.frba.dds.common.messaging.EventsTypeEnum;
import ar.edu.utn.frba.dds.notificacion.main.services.dtos.MedioDeContactoDto;

import java.util.List;

public interface NotificacionService {
    public void notificarInactividad(Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario, String nombreDestinatario, List<MedioDeContactoDto> contactos);
    public void notificarAsignacionEntidad(Long idDestinatarioOrigen, String nombreEntidad, List<MedioDeContactoDto> contactos, String detalleDonacion);
    public void notificarAsignacionDonante(Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario, String nombreDonante, List<MedioDeContactoDto> contactosDonante, String detalleDonacion, String nombreEntidad);
    public void enviarNotificacionGeneral(Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario, String nombreDestinatario, List<MedioDeContactoDto> contactos, String mensaje);
    void notifyTruckRoute(String name, List<MedioDeContactoDto> contacts, EventsTypeEnum routeStatus);
}

