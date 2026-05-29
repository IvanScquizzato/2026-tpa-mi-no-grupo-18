package ar.edu.utn.frba.dds.notificacionService.main.services;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.Notificador.Notificador;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.destinatario.Destinatario;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.gestorNotificacion.GestorNotificaciones;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.MedioDeContacto;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.TipoDeContacto;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;
import ar.edu.utn.frba.dds.notificacionService.main.services.dtos.MedioDeContactoDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificacionServiceImpl implements NotificacionService {

    @Autowired
    private List<Notificador> notificadores;

    @Override
    public void notificarInactividad(String nombreDestinatario, List<MedioDeContactoDto> contactos) {
        String mensaje = "Hola " + nombreDestinatario + ", hace tiempo que no sabemos de vos. ¡Incentivate a realizar una nueva donación!";
        enviarNotificacion(contactos, nombreDestinatario, mensaje);
    }

    @Override
    public void notificarAsignacionEntidad(String nombreEntidad, List<MedioDeContactoDto> contactos, String detalleDonacion) {
        String mensaje = "¡Hola " + nombreEntidad + "! Se te ha asignado una donación: " + detalleDonacion;
        enviarNotificacion(contactos, nombreEntidad, mensaje);
    }

    @Override
    public void notificarAsignacionDonante(String nombreDonante, List<MedioDeContactoDto> contactosDonante, String detalleDonacion, String nombreEntidad) {
        String mensaje = "¡Hola " + nombreDonante + "! Tu donación de " + detalleDonacion + " ha sido asignada a " + nombreEntidad + ".";
        enviarNotificacion(contactosDonante, nombreDonante, mensaje);
    }

    @Override
    public void enviarNotificacionGeneral(String nombreDestinatario, List<MedioDeContactoDto> contactos, String mensaje) {
        enviarNotificacion(contactos, nombreDestinatario, mensaje);
    }

    private void enviarNotificacion(List<MedioDeContactoDto> contactosDto, String nombre, String mensaje) {
        List<MedioDeContacto> contactosMapeados = contactosDto.stream()
                .map(this::mapearMedioDeContacto)
                .collect(Collectors.toList());

        Destinatario destinatario = new Destinatario(nombre, contactosMapeados);
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario(destinatario);
        notificacion.setMensaje(mensaje);

        GestorNotificaciones gestorNotificaciones = new GestorNotificaciones(notificadores);
        gestorNotificaciones.despachadorDeNotificaciones(notificacion, mensaje);
    }

    private MedioDeContacto mapearMedioDeContacto(MedioDeContactoDto dto) {
        TipoDeContacto tipoMapeado;
        try {
            tipoMapeado = TipoDeContacto.valueOf(dto.getTipo().toUpperCase());
        } catch (Exception e) {
            tipoMapeado = TipoDeContacto.SMS;
        }
        return new MedioDeContacto(dto.getValor(), tipoMapeado, true);
    }
}
