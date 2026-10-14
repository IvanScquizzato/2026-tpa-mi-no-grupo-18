package ar.edu.utn.frba.dds.donaciones.main.infrastructure.impl;

import ar.edu.utn.frba.dds.donaciones.main.infrastructure.NotificacionClient;
import ar.edu.utn.frba.dds.donaciones.main.dtos.notificacion.NotificacionRequestDto;
import ar.edu.utn.frba.dds.donaciones.main.dtos.notificacion.MedioDeContactoDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
public class NotificacionRestAdapter implements NotificacionClient {

    private final RestTemplate restTemplate;
    private final String notificacionServiceUri;

    public NotificacionRestAdapter(RestTemplate restTemplate, @Value("${services.notificaciones.url}") String notificacionServiceUri) {
        this.restTemplate = restTemplate;
        this.notificacionServiceUri = notificacionServiceUri;
    }

    @Override
    public void notificarInactividad(String nombre, List<MedioDeContactoDto> contactos) {
        String uri = notificacionServiceUri + "/notificaciones/inactividad";
        NotificacionRequestDto body = new NotificacionRequestDto();
        body.setNombre(nombre);
        body.setContactos(contactos);
        restTemplate.postForEntity(uri, body, Void.class);
    }

    @Override
    public void notificarAsignacionEntidad(String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion) {
        String uri = notificacionServiceUri + "/notificaciones/asignacion-entidad";
        NotificacionRequestDto body = new NotificacionRequestDto();
        body.setNombre(nombre);
        body.setContactos(contactos);
        body.setDetalleDonacion(detalleDonacion);
        restTemplate.postForEntity(uri, body, Void.class);
    }

    @Override
    public void notificarAsignacionDonante(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion, String nombreEntidad) {
        String uri = notificacionServiceUri + "/notificaciones/asignacion-donante";
        NotificacionRequestDto body = new NotificacionRequestDto();
        body.setIdDestinatarioOrigen(idUsuarioAuth);
        body.setTipoDestinatario(tipoDestinatario);
        body.setNombre(nombre);
        body.setContactos(contactos);
        body.setDetalleDonacion(detalleDonacion);
        body.setNombreEntidad(nombreEntidad);
        restTemplate.postForEntity(uri, body, Void.class);
    }

    @Override
    public void enviarNotificacionGeneral(Long idUsuarioAuth, String tipoDestinatario, String nombre, List<MedioDeContactoDto> contactos, String mensaje) {
        String uri = notificacionServiceUri + "/notificaciones/enviar";
        NotificacionRequestDto body = new NotificacionRequestDto();
        body.setIdDestinatarioOrigen(idUsuarioAuth);
        body.setTipoDestinatario(tipoDestinatario);
        body.setNombre(nombre);
        body.setContactos(contactos);
        body.setMensaje(mensaje);
        restTemplate.postForEntity(uri, body, Void.class);
    }
}
