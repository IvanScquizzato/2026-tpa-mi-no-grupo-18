package ar.edu.utn.frba.dds.donaciones.main.infrastructure;

import ar.edu.utn.frba.dds.donaciones.main.dtos.notificacion.MedioDeContactoDto;
import java.util.List;

public interface NotificacionClient {
    void notificarInactividad(String nombre, List<MedioDeContactoDto> contactos);
    void notificarInactividad(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos);

    void notificarAsignacionEntidad(String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion);
    void notificarAsignacionEntidad(Long idUsuarioAuth, String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion);
    void notificarAsignacionEntidad(Long idUsuarioAuth, String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion, Long referenciaEvento);

    void notificarAsignacionDonante(String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion, String nombreEntidad);
    void notificarAsignacionDonante(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion, String nombreEntidad);
    void notificarAsignacionDonante(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion, String nombreEntidad, Long referenciaEvento);

    void enviarNotificacionGeneral(String nombre, List<MedioDeContactoDto> contactos, String mensaje);
    void enviarNotificacionGeneral(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos, String mensaje);
    void enviarNotificacionGeneral(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos, String mensaje, Long referenciaEvento);

    void notificarInicioRuta(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos, String urlSeguimiento, String mensaje);
    void notificarInicioRuta(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos, String urlSeguimiento, String mensaje, Long referenciaEvento);

    void notificarEntregaFallida(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos, String nombreEntidad, String motivoFalla, String mensaje);
    void notificarEntregaFallida(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos, String nombreEntidad, String motivoFalla, String mensaje, Long referenciaEvento);

    void notificarEntregaExitosa(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion, String nombreEntidad, String camionInfo);
    void notificarEntregaExitosa(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion, String nombreEntidad, String camionInfo, Long referenciaEvento);
}
