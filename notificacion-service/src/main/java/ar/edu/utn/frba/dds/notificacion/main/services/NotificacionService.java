package ar.edu.utn.frba.dds.notificacion.main.services;

import ar.edu.utn.frba.dds.notificacion.main.controllers.dtos.NotificacionResponseDto;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.destinatario.TipoDestinatario;
import ar.edu.utn.frba.dds.notificacion.main.services.dtos.MedioDeContactoDto;
import java.util.List;



public interface NotificacionService {
    void notificarInactividad(String nombreDestinatario, List<MedioDeContactoDto> contactos);
    void notificarInactividad(Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario, String nombreDestinatario, List<MedioDeContactoDto> contactos);

    void notificarAsignacionEntidad(String nombreEntidad, List<MedioDeContactoDto> contactos, String detalleDonacion);
    void notificarAsignacionEntidad(Long idDestinatarioOrigen, String nombreEntidad, List<MedioDeContactoDto> contactos, String detalleDonacion);

    void notificarAsignacionDonante(String nombreDonante, List<MedioDeContactoDto> contactosDonante, String detalleDonacion, String nombreEntidad);
    void notificarAsignacionDonante(Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario, String nombreDonante, List<MedioDeContactoDto> contactosDonante, String detalleDonacion, String nombreEntidad);

    void enviarNotificacionGeneral(String nombreDestinatario, List<MedioDeContactoDto> contactos, String mensaje);
    void enviarNotificacionGeneral(Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario, String nombreDestinatario, List<MedioDeContactoDto> contactos, String mensaje);

    List<NotificacionResponseDto> obtenerNotificacionesDeDestinatario(Long idDestinatarioOrigen);
}

