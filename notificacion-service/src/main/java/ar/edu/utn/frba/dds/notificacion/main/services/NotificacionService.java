package ar.edu.utn.frba.dds.notificacion.main.services;

import ar.edu.utn.frba.dds.common.messaging.EventsTypeEnum;
import ar.edu.utn.frba.dds.common.messaging.NotificationResponseDto;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.destinatario.TipoDestinatario;
import ar.edu.utn.frba.dds.notificacion.main.services.dtos.MedioDeContactoDto;

import java.util.List;
import java.util.UUID;

public interface NotificacionService {
    void notificarInactividad(String nombreDestinatario, List<MedioDeContactoDto> contactos);
    void notificarInactividad(Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario, String nombreDestinatario, List<MedioDeContactoDto> contactos);
    void notificarInactividad(UUID eventId, Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario, String nombreDestinatario, List<MedioDeContactoDto> contactos);

    void notificarAsignacionEntidad(String nombreEntidad, List<MedioDeContactoDto> contactos, String detalleDonacion);
    void notificarAsignacionEntidad(Long idDestinatarioOrigen, String nombreEntidad, List<MedioDeContactoDto> contactos, String detalleDonacion);
    void notificarAsignacionEntidad(UUID eventId, Long idDestinatarioOrigen, String nombreEntidad, List<MedioDeContactoDto> contactos, String detalleDonacion);

    void notificarAsignacionDonante(String nombreDonante, List<MedioDeContactoDto> contactosDonante, String detalleDonacion, String nombreEntidad);
    void notificarAsignacionDonante(Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario, String nombreDonante, List<MedioDeContactoDto> contactosDonante, String detalleDonacion, String nombreEntidad);
    void notificarAsignacionDonante(UUID eventId, Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario, String nombreDonante, List<MedioDeContactoDto> contactosDonante, String detalleDonacion, String nombreEntidad);

    void enviarNotificacionGeneral(String nombreDestinatario, List<MedioDeContactoDto> contactos, String mensaje);
    void enviarNotificacionGeneral(Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario, String nombreDestinatario, List<MedioDeContactoDto> contactos, String mensaje);
    void enviarNotificacionGeneral(UUID eventId, Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario, String nombreDestinatario, List<MedioDeContactoDto> contactos, String mensaje);

    void notifyTruckRoute(String name, List<MedioDeContactoDto> contacts, EventsTypeEnum routeStatus);

    void notificarAdministradores(String mensaje);
    void notificarAdministradores(UUID eventId, String mensaje);

    List<NotificationResponseDto> obtenerNotificacionesDeDestinatario(Long idDestinatarioOrigen);
    List<NotificationResponseDto> obtenerNotificacionesDeDestinatario(Long idDestinatarioOrigen, String rol);

    /**
     * Reintenta las entregas por contacto que quedaron en ERROR y cuyo backoff ya venció.
     *
     * @return cantidad de entregas reintentadas
     */
    int reintentarErrores();
}
