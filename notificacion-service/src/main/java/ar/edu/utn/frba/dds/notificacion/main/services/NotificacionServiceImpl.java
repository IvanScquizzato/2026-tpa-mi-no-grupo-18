package ar.edu.utn.frba.dds.notificacion.main.services;

import ar.edu.utn.frba.dds.common.messaging.EventsTypeEnum;
import ar.edu.utn.frba.dds.common.messaging.NotificationResponseDto;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.Notificador.Notificador;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.destinatario.Destinatario;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.destinatario.TipoDestinatario;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.estadosNotificacion.TipoDeEstado;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.gestorNotificacion.GestorNotificaciones;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.medioDeContacto.MedioDeContacto;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.medioDeContacto.TipoDeContacto;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion.Notificacion;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion.PlantillaCanal;
import ar.edu.utn.frba.dds.notificacion.main.repositories.DestinatarioRepository;
import ar.edu.utn.frba.dds.notificacion.main.repositories.NotificacionRepository;
import ar.edu.utn.frba.dds.notificacion.main.services.dtos.MedioDeContactoDto;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class NotificacionServiceImpl implements NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionServiceImpl.class);

    @Autowired
    private List<Notificador> notificadores;

    @Autowired
    private NotificacionRepository repository;

    @Autowired
    private DestinatarioRepository destinatarioRepository;

    @Autowired
    private Environment env;

    @Override
    public void notificarInactividad(String nombreDestinatario, List<MedioDeContactoDto> contactos) {
        notificarInactividad(null, TipoDestinatario.PERSONA_FISICA, nombreDestinatario, contactos);
    }

    @Override
    public void notificarInactividad(Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario, String nombreDestinatario, List<MedioDeContactoDto> contactos) {
        try {
            TipoDestinatario tipo = tipoDestinatario != null ? tipoDestinatario : TipoDestinatario.PERSONA_FISICA;
            Notificacion notificacion = crearNotificacionBase(idDestinatarioOrigen, tipo, nombreDestinatario, contactos);
            notificacion.setMensaje("Hola " + nombreDestinatario + ", hace más de 20 días que no registrás interacción en la plataforma. ¡Te invitamos a realizar una nueva donación para seguir ayudando!");
            enviar(notificacion);
        } catch (Exception e) {
            log.error("Error en notificarInactividad: {}", e.getMessage(), e);
        }
    }

    @Override
    public void notificarAsignacionEntidad(String nombreEntidad, List<MedioDeContactoDto> contactos, String detalleDonacion) {
        notificarAsignacionEntidad(null, nombreEntidad, contactos, detalleDonacion);
    }

    @Override
    public void notificarAsignacionEntidad(Long idDestinatarioOrigen, String nombreEntidad, List<MedioDeContactoDto> contactos, String detalleDonacion) {
        try {
            log.info("[Flujo 4] Procesando notificación de asignación para Entidad Beneficiaria '{}' (idDestinatarioOrigen={}, contactos={}).",
                    nombreEntidad, idDestinatarioOrigen, contactos != null ? contactos.size() : 0);
            Notificacion notificacion = crearNotificacionBase(idDestinatarioOrigen, TipoDestinatario.ENTIDAD, nombreEntidad, contactos);
            notificacion.setMensaje("Se ha asignado una nueva donación para " + nombreEntidad + ": " + detalleDonacion + ".");

            PlantillaCanal plantilla = notificacion.getPlantillaCanal();
            Map<String, String> variables = plantilla.getVariables();
            variables.put("1", nombreEntidad);
            variables.put("2", detalleDonacion);
            plantilla.setNombrePlantilla("DONACION_ASIGNADA_ENTIDAD");

            enviar(notificacion);
            log.info("[Flujo 4] Notificación de asignación despachada a Entidad Beneficiaria '{}' (notificacionId={}).",
                    nombreEntidad, notificacion.getId());
        } catch (Exception e) {
            log.error("[Flujo 4] Error en notificarAsignacionEntidad para '{}': {}", nombreEntidad, e.getMessage(), e);
        }
    }

    @Override
    public void notificarAsignacionDonante(String nombreDonante, List<MedioDeContactoDto> contactosDonante, String detalleDonacion, String nombreEntidad) {
        notificarAsignacionDonante(null, TipoDestinatario.PERSONA_FISICA, nombreDonante, contactosDonante, detalleDonacion, nombreEntidad);
    }

    @Override
    public void notificarAsignacionDonante(Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario, String nombreDonante, List<MedioDeContactoDto> contactosDonante, String detalleDonacion, String nombreEntidad) {
        try {
            log.info("[Flujo 4] Procesando notificación de asignación para Persona Donante '{}' (idDestinatarioOrigen={}, entidadDestino='{}', contactos={}).",
                    nombreDonante, idDestinatarioOrigen, nombreEntidad, contactosDonante != null ? contactosDonante.size() : 0);
            TipoDestinatario tipo = tipoDestinatario != null ? tipoDestinatario : TipoDestinatario.PERSONA_FISICA;
            Notificacion notificacion = crearNotificacionBase(idDestinatarioOrigen, tipo, nombreDonante, contactosDonante);
            notificacion.setMensaje("¡Buenas noticias, " + nombreDonante + "! Tu donación (" + detalleDonacion + ") ha sido asignada a " + nombreEntidad + ".");

            PlantillaCanal plantilla = notificacion.getPlantillaCanal();
            Map<String, String> variables = plantilla.getVariables();
            variables.put("1", nombreDonante);
            variables.put("2", detalleDonacion);
            variables.put("3", nombreEntidad);
            plantilla.setNombrePlantilla("DONACION_ASIGNADA_DONANTE");

            enviar(notificacion);
            log.info("[Flujo 4] Notificación de asignación despachada a Persona Donante '{}' (notificacionId={}, entidadDestino='{}').",
                    nombreDonante, notificacion.getId(), nombreEntidad);
        } catch (Exception e) {
            log.error("[Flujo 4] Error en notificarAsignacionDonante para '{}': {}", nombreDonante, e.getMessage(), e);
        }
    }

    @Override
    public void enviarNotificacionGeneral(String nombreDestinatario, List<MedioDeContactoDto> contactos, String mensaje) {
        enviarNotificacionGeneral(null, null, nombreDestinatario, contactos, mensaje);
    }

    @Override
    public void enviarNotificacionGeneral(Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario, String nombreDestinatario, List<MedioDeContactoDto> contactos, String mensaje) {
        try {
            Notificacion notificacion = crearNotificacionBase(idDestinatarioOrigen, tipoDestinatario, nombreDestinatario, contactos);
            notificacion.setMensaje(mensaje);
            enviar(notificacion);
        } catch (Exception e) {
            log.error("Error en enviarNotificacionGeneral: {}", e.getMessage(), e);
        }
    }

    @Override
    public void notifyTruckRoute(String name, List<MedioDeContactoDto> contacts, EventsTypeEnum routeStatus) {
        try {
            Notificacion notification = crearNotificacionBase(null, TipoDestinatario.PERSONA_FISICA, name, contacts);
            String message = switch (routeStatus) {
                case EventsTypeEnum.ENTREGA_EXITO ->
                        "Hola, " + name + ". Queríamos avisarte que tu donación fue entregada con éxito!";
                case EventsTypeEnum.ENTREGA_FALLIDA ->
                        "Hola, " + name + ". Tuvimos un inconveniente para entregar tu pedido. Podés ver el motivo en la plataforma.";
                case EventsTypeEnum.INICIO_RUTA ->
                        "Hola, " + name + ". Queríamos avisarte que tu donación salió en camino!";
                default -> throw new IllegalStateException("Unexpected value: " + routeStatus);
            };
            notification.setMensaje(message);
            enviar(notification);
        } catch (Exception e) {
            log.error("Error en notifyTruckRoute: {}", e.getMessage(), e);
        }
    }

    private Notificacion crearNotificacionBase(Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario, String nombre, List<MedioDeContactoDto> contactosDto) {
        List<MedioDeContacto> contactosMapeados = new ArrayList<>();
        if (contactosDto != null) {
            contactosMapeados = contactosDto.stream()
                    .map(this::mapearMedioDeContacto)
                    .collect(Collectors.toList());
        }

        Destinatario destinatario = null;
        if (idDestinatarioOrigen != null && tipoDestinatario != null) {
            destinatario = destinatarioRepository.findByIdDestinatarioOrigenAndTipoDestinatario(idDestinatarioOrigen, tipoDestinatario)
                    .orElse(null);
        } else if (idDestinatarioOrigen != null) {
            destinatario = destinatarioRepository.findByIdDestinatarioOrigen(idDestinatarioOrigen)
                    .orElse(null);
        }

        if (destinatario == null) {
            destinatario = new Destinatario(idDestinatarioOrigen, tipoDestinatario, nombre, contactosMapeados);
        } else {
            if (nombre != null && !nombre.isBlank()) {
                destinatario.setNombreCompleto(nombre);
            }
            if (tipoDestinatario != null) {
                destinatario.setTipoDestinatario(tipoDestinatario);
            }
            if (!contactosMapeados.isEmpty()) {
                destinatario.setMediosDeContactos(contactosMapeados);
            }
        }

        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario(destinatario);
        notificacion.setEstadoNotificaciones(new ArrayList<>());

        PlantillaCanal plantilla = new PlantillaCanal();
        plantilla.setAsunto("Notificación de DonaTrack");
        plantilla.setRemitente("no-reply@donatrack.org");
        notificacion.setPlantillaCanal(plantilla);

        return notificacion;
    }

    @Override
    public void notificarAdministradores(String mensaje) {
        List<Destinatario> admins = new ArrayList<>(destinatarioRepository.findByTipoDestinatario(TipoDestinatario.ADMINISTRADOR));
        if (admins.isEmpty()) {
            String adminEmail = env.getProperty("app.admin-email", "admin@donatrack.org");
            log.debug("[Flujo Error 3] No existen destinatarios ADMINISTRADOR persistidos; creando destinatario por defecto '{}'.", adminEmail);
            Destinatario adminDestinatario = new Destinatario();
            adminDestinatario.setNombreCompleto("Administradores");
            adminDestinatario.setTipoDestinatario(TipoDestinatario.ADMINISTRADOR);
            adminDestinatario.setMediosDeContactos(new ArrayList<>(List.of(
                    new MedioDeContacto(adminEmail, TipoDeContacto.EMAIL, true)
            )));
            admins.add(destinatarioRepository.save(adminDestinatario));
        }

        log.info("[Flujo Error 3] Enviando alerta de incidente a {} Persona(s) Administradora(s): mensaje='{}'.",
                admins.size(), mensaje);
        for (Destinatario admin : admins) {
            Notificacion notif = new Notificacion();
            notif.setDestinatario(admin);
            notif.setMensaje(mensaje);
            notif.registrarEvento(TipoDeEstado.CREADA);
            enviar(notif);
        }
    }

    private void enviar(Notificacion notificacion) {
        if (notificacion.getEstadoNotificaciones().isEmpty()) {
            notificacion.registrarEvento(TipoDeEstado.CREADA);
        }
        // 1. Guardamos la notificación inicialmente (Estado Pendiente/Creada)
        repository.save(notificacion);

        // 2. Si hay notificadores externos (Twilio, Mail), enviamos
        if (notificadores != null && !notificadores.isEmpty()) {
            GestorNotificaciones gestorNotificaciones = new GestorNotificaciones(notificadores);
            gestorNotificaciones.despachadorDeNotificaciones(notificacion, notificacion.getMensaje());
            repository.save(notificacion);
        }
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

    @Override
    public List<NotificationResponseDto> obtenerNotificacionesDeDestinatario(Long idDestinatarioOrigen) {
        return obtenerNotificacionesDeDestinatario(idDestinatarioOrigen, null);
    }

    @Override
    public List<NotificationResponseDto> obtenerNotificacionesDeDestinatario(Long idDestinatarioOrigen, String rol) {
        List<Notificacion> resultado = new ArrayList<>();
        if (idDestinatarioOrigen != null) {
            resultado.addAll(repository.findByDestinatario_IdDestinatarioOrigenOrderByIdDesc(idDestinatarioOrigen));
        }
        if (rol != null && rol.toUpperCase().contains("ADMINISTRADOR")) {
            List<Notificacion> deRolAdmin = repository.findByDestinatario_TipoDestinatarioOrderByIdDesc(TipoDestinatario.ADMINISTRADOR);
            for (Notificacion n : deRolAdmin) {
                if (resultado.stream().noneMatch(existente -> existente.getId().equals(n.getId()))) {
                    resultado.add(n);
                }
            }
            resultado.sort((a, b) -> Long.compare(b.getId(), a.getId()));
        }
        return resultado.stream()
                .map(notificacion -> new NotificationResponseDto(
                        notificacion.getId(),
                        notificacion.getMensaje(),
                        obtenerFechaDeCreacion(notificacion)
                ))
                .toList();
    }

    private LocalDateTime obtenerFechaDeCreacion(Notificacion notificacion) {
        if (notificacion.getEstadoNotificaciones() == null || notificacion.getEstadoNotificaciones().isEmpty()) {
            return LocalDateTime.now();
        }
        return notificacion.getEstadoNotificaciones().get(0).getFechaHora();
    }
}
