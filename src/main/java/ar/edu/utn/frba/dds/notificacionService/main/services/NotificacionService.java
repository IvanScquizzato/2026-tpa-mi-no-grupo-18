package ar.edu.utn.frba.dds.notificacionService.main.services;

import ar.edu.utn.frba.dds.notificacionService.main.services.dtos.MedioDeContactoDto;
import java.util.List;

public interface NotificacionService {
    void notificarInactividad(String nombreDestinatario, List<MedioDeContactoDto> contactos);
    void notificarAsignacionEntidad(String nombreEntidad, List<MedioDeContactoDto> contactos, String detalleDonacion);
    void notificarAsignacionDonante(String nombreDonante, List<MedioDeContactoDto> contactosDonante, String detalleDonacion, String nombreEntidad);
    void enviarNotificacionGeneral(String nombreDestinatario, List<MedioDeContactoDto> contactos, String mensaje);
}
