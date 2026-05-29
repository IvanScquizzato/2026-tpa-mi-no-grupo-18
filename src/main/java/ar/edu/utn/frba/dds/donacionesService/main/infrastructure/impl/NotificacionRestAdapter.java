package ar.edu.utn.frba.dds.donacionesService.main.infrastructure.impl;

import ar.edu.utn.frba.dds.donacionesService.main.infrastructure.NotificacionClient;
import ar.edu.utn.frba.dds.notificacionService.main.controllers.dtos.NotificacionRequestDto;
import ar.edu.utn.frba.dds.notificacionService.main.services.dtos.MedioDeContactoDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
public class NotificacionRestAdapter implements NotificacionClient {

    private final RestTemplate restTemplate;
    private final String notificacionServiceUri;
    private final String notificacionesPort;
    public NotificacionRestAdapter(RestTemplate restTemplate, @Value("${notificaciones-port}") String notificacionesPort) {
        this.restTemplate = restTemplate;
        this.notificacionesPort = notificacionesPort;
        // El servicio de notificaciones corre en el puerto 8082
        this.notificacionServiceUri = "http://localhost:"+this.notificacionesPort+"/notificaciones";
    }

    @Override
    public void notificarInactividad(String nombre, List<MedioDeContactoDto> contactos) {
        String uri = notificacionServiceUri + "/inactividad";
        NotificacionRequestDto body = new NotificacionRequestDto();
        body.setNombre(nombre);
        body.setContactos(contactos);
        restTemplate.postForEntity(uri, body, Void.class);
    }

    @Override
    public void notificarAsignacionEntidad(String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion) {
        String uri = notificacionServiceUri + "/asignacion-entidad";
        NotificacionRequestDto body = new NotificacionRequestDto();
        body.setNombre(nombre);
        body.setContactos(contactos);
        body.setDetalleDonacion(detalleDonacion);
        restTemplate.postForEntity(uri, body, Void.class);
    }

    @Override
    public void notificarAsignacionDonante(String nombre, List<MedioDeContactoDto> contactos, String detalleDonacion, String nombreEntidad) {
        String uri = notificacionServiceUri + "/asignacion-donante";
        NotificacionRequestDto body = new NotificacionRequestDto();
        body.setNombre(nombre);
        body.setContactos(contactos);
        body.setDetalleDonacion(detalleDonacion);
        body.setNombreEntidad(nombreEntidad);
        restTemplate.postForEntity(uri, body, Void.class);
    }

    @Override
    public void enviarNotificacionGeneral(String nombre, List<MedioDeContactoDto> contactos, String mensaje) {
        String uri = notificacionServiceUri + "/enviar";
        NotificacionRequestDto body = new NotificacionRequestDto();
        body.setNombre(nombre);
        body.setContactos(contactos);
        body.setMensaje(mensaje);
        restTemplate.postForEntity(uri, body, Void.class);
    }
}
