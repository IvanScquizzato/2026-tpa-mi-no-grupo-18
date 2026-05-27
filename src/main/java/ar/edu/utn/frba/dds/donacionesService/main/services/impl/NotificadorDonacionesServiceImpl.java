package ar.edu.utn.frba.dds.donacionesService.main.services.impl;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.Donante;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donacionesService.main.services.NotificadorDonacionesService;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.destinatario.Destinatario;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.gestorNotificacion.GestorNotificaciones;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.MedioDeContacto;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.TipoDeContacto;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificadorDonacionesServiceImpl implements NotificadorDonacionesService {

    @Autowired
    private GestorNotificaciones gestorNotificaciones;

    @Override
    public void notificarInactividad(Donante donante) {
        String mensaje = "Hola " + obtenerNombreDonante(donante) + ", hace tiempo que no sabemos de vos. ¡Incentivate a realizar una nueva donación!";
        enviarNotificacion(donante.getContactos(), obtenerNombreDonante(donante), mensaje);
    }

    @Override
    public void notificarAsignacionEntidad(EntidadBeneficiaria entidad, Donacion donacion) {
        String mensaje = "¡Hola " + entidad.getRazonSocial() + "! Se te ha asignado una donación: " + donacion.getDescripcionGeneral();
        enviarNotificacion(entidad.getContactos(), entidad.getRazonSocial(), mensaje);
    }

    @Override
    public void notificarAsignacionDonante(Donante donante, Donacion donacion, EntidadBeneficiaria entidad) {
        String mensaje = "¡Hola " + obtenerNombreDonante(donante) + "! Tu donación de " + donacion.getDescripcionGeneral() + " ha sido asignada a " + entidad.getRazonSocial() + ".";
        enviarNotificacion(donante.getContactos(), obtenerNombreDonante(donante), mensaje);
    }

    private void enviarNotificacion(List<ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.MedioDeContacto> contactosOriginales, String nombre, String mensaje) {
        List<MedioDeContacto> contactosMapeados = contactosOriginales.stream()
                .map(this::mapearMedioDeContacto)
                .collect(Collectors.toList());

        Destinatario destinatario = new Destinatario(nombre, contactosMapeados);
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario(destinatario);
        notificacion.setMensaje(mensaje);

        gestorNotificaciones.despachadorDeNotificaciones(notificacion, mensaje);
    }

    private MedioDeContacto mapearMedioDeContacto(ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.MedioDeContacto original) {
        TipoDeContacto tipoMapeado;
        switch (original.getTipoDeContacto()) {
            case EMAIL: tipoMapeado = TipoDeContacto.EMAIL; break;
            case WHATSAPP: tipoMapeado = TipoDeContacto.WHATSAPP; break;
            default: tipoMapeado = TipoDeContacto.SMS; break;
        }

        return new MedioDeContacto(original.getValorDelContacto(), tipoMapeado, true);
    }

    private String obtenerNombreDonante(Donante donante) {
        if (donante.getDatosDePersonaHumana() != null) {
            return donante.getDatosDePersonaHumana().getNombre() + " " + donante.getDatosDePersonaHumana().getApellido();
        } else if (donante.getDatosDeEntidadRepresentada() != null) {
            return donante.getDatosDeEntidadRepresentada().getRazonSocial();
        }
        return "Donante";
    }
}
