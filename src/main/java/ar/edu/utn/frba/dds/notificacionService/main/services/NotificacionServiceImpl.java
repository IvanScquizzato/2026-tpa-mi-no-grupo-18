package ar.edu.utn.frba.dds.notificacionService.main.services;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.Notificador.Notificador;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.destinatario.Destinatario;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.gestorNotificacion.GestorNotificaciones;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.MedioDeContacto;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.medioDeContacto.TipoDeContacto;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;
import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.PlantillaCanal;
import ar.edu.utn.frba.dds.notificacionService.main.repositories.NotificacionRepository;
import ar.edu.utn.frba.dds.notificacionService.main.services.dtos.MedioDeContactoDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class NotificacionServiceImpl implements NotificacionService {

    @Autowired
    private List<Notificador> notificadores;

    @Autowired
    private NotificacionRepository repository;

    @Autowired
    private Environment env;

    @Override
    public void notificarInactividad(String nombreDestinatario, List<MedioDeContactoDto> contactos) {
        try {
            Notificacion notificacion = crearNotificacionBase(nombreDestinatario, contactos);
            notificacion.setMensaje("Hola " + nombreDestinatario + ", hace tiempo que no sabemos de vos. ¡Incentivate a realizar una nueva donación!");
            enviar(notificacion);
        } catch (Exception e) {
            System.err.println("Error en notificarInactividad: " + e.getMessage());
        }
    }

    @Override
    public void notificarAsignacionEntidad(String nombreEntidad, List<MedioDeContactoDto> contactos, String detalleDonacion) {
        try {
            Notificacion notificacion = crearNotificacionBase(nombreEntidad, contactos);
            
            // Versión ultra-compacta (Bajo 160 caracteres para SMS Trial)
            String mensajeCompacto = "NUEVA DONACION ASIGNADA\n" +
                                   "Hola " + nombreEntidad + ", se te asigno:\n" +
                                   "Detalle: " + detalleDonacion + "\n" +
                                   "Por favor coordina recepcion. ¡Gracias!";
            
            notificacion.setMensaje(mensajeCompacto);
            
            PlantillaCanal plantilla = notificacion.getPlantillaCanal();
            Map<String, String> variables = plantilla.getVariables();
            variables.put("1", nombreEntidad);
            variables.put("2", detalleDonacion);
            
            enviar(notificacion);
        } catch (Exception e) {
            System.err.println("Error en notificarAsignacionEntidad: " + e.getMessage());
        }
    }

    @Override
    public void notificarAsignacionDonante(String nombreDonante, List<MedioDeContactoDto> contactosDonante, String detalleDonacion, String nombreEntidad) {
        try {
            Notificacion notificacion = crearNotificacionBase(nombreDonante, contactosDonante);
            
            // Formato enriquecido pero sin emojis
            String mensajeRico = "¡GRACIAS POR TU DONACION!\n" +
                               "--------------------------------\n" +
                               "Hola " + nombreDonante + ", ¡tu generosidad es increible!\n\n" +
                               "Confirmamos que tu donacion ha sido asignada:\n" +
                               "Detalle: " + detalleDonacion + "\n" +
                               "Entidad: " + nombreEntidad + "\n\n" +
                               "Gracias a vos, hoy estamos un paso mas cerca de ayudar a quienes mas lo necesitan.";
            
            notificacion.setMensaje(mensajeRico);
            
            PlantillaCanal plantilla = notificacion.getPlantillaCanal();
            Map<String, String> variables = plantilla.getVariables();
            variables.put("1", nombreDonante);
            variables.put("2", detalleDonacion);
            variables.put("3", nombreEntidad);
            
            enviar(notificacion);
        } catch (Exception e) {
            System.err.println("Error en notificarAsignacionDonante: " + e.getMessage());
        }
    }

    @Override
    public void enviarNotificacionGeneral(String nombreDestinatario, List<MedioDeContactoDto> contactos, String mensaje) {
        try {
            Notificacion notificacion = crearNotificacionBase(nombreDestinatario, contactos);
            notificacion.setMensaje(mensaje);
            enviar(notificacion);
        } catch (Exception e) {
            System.err.println("Error en enviarNotificacionGeneral: " + e.getMessage());
        }
    }

    private Notificacion crearNotificacionBase(String nombre, List<MedioDeContactoDto> contactosDto) {
        List<MedioDeContacto> contactosMapeados = new ArrayList<>();
        if (contactosDto != null) {
            contactosMapeados = contactosDto.stream()
                    .map(this::mapearMedioDeContacto)
                    .collect(Collectors.toList());
        }

        Destinatario destinatario = new Destinatario(nombre, contactosMapeados);
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario(destinatario);
        notificacion.setEstadoNotificaciones(new ArrayList<>());
        
        PlantillaCanal plantilla = new PlantillaCanal();
        plantilla.setAsunto("Notificación de DonaTrack");
        plantilla.setRemitente("no-reply@donatrack.org");
        notificacion.setPlantillaCanal(plantilla);
        
        return notificacion;
    }

    private void enviar(Notificacion notificacion) {
        if (notificadores == null || notificadores.isEmpty()) {
            System.err.println("No hay notificadores configurados");
            return;
        }

        // 1. Guardamos la notificación inicialmente (Estado Pendiente/Creada)
        repository.guardar(notificacion);

        // 2. El Gestor se encarga de enviar y actualizar el objeto Notificacion con nuevos estados
        GestorNotificaciones gestorNotificaciones = new GestorNotificaciones(notificadores);
        gestorNotificaciones.despachadorDeNotificaciones(notificacion, notificacion.getMensaje());

        // 3. Volvemos a guardar para persistir los cambios de estado (ENVIADA o ERROR)
        repository.guardar(notificacion);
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
