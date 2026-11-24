package ar.edu.utn.frba.dds.notificacion.main.services;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.common.messaging.EventsTypeEnum;
import ar.edu.utn.frba.dds.common.messaging.NotificationResponseDto;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificador.Notificador;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.destinatario.Destinatario;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.destinatario.TipoDestinatario;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.estadosNotificacion.TipoDeEstado;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.gestorNotificacion.GestorNotificaciones;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.medioDeContacto.MedioDeContacto;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.medioDeContacto.TipoDeContacto;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion.EntregaNotificacion;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion.EntregaNotificacion.EstadoEntrega;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion.Notificacion;
import ar.edu.utn.frba.dds.notificacion.main.modelsEntities.notificacion.PlantillaCanal;
import ar.edu.utn.frba.dds.notificacion.main.repositories.DestinatarioRepository;
import ar.edu.utn.frba.dds.notificacion.main.repositories.EntregaNotificacionRepository;
import ar.edu.utn.frba.dds.notificacion.main.repositories.NotificacionRepository;
import ar.edu.utn.frba.dds.notificacion.main.services.dtos.MedioDeContactoDto;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.dao.DataIntegrityViolationException;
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
    private EntregaNotificacionRepository entregaRepository;

    @Autowired
    private DestinatarioRepository destinatarioRepository;

    @Autowired
    private Environment env;

    @Value("${donatrack.events.scheduler.max-intentos:5}")
    private int maxIntentos;

    @Value("${donatrack.events.scheduler.backoff-base-ms:30000}")
    private long backoffBaseMs;

    @Override
    public void notificarInactividad(String nombreDestinatario, List<MedioDeContactoDto> contactos) {
        notificarInactividad(null, null, TipoDestinatario.PERSONA_FISICA, nombreDestinatario, contactos);
    }

    @Override
    public void notificarInactividad(Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario,
                                     String nombreDestinatario, List<MedioDeContactoDto> contactos) {
        notificarInactividad(null, idDestinatarioOrigen, tipoDestinatario, nombreDestinatario, contactos);
    }

    @Override
    public void notificarInactividad(UUID eventId, Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario,
                                     String nombreDestinatario, List<MedioDeContactoDto> contactos) {
        TipoDestinatario tipo = tipoDestinatario != null ? tipoDestinatario : TipoDestinatario.PERSONA_FISICA;
        Notificacion notificacion = crearNotificacionBase(eventId, idDestinatarioOrigen, tipo, nombreDestinatario, contactos);
        notificacion.setMensaje("Hola " + nombreDestinatario + ", hace más de 20 días que no registrás interacción en la plataforma. ¡Te invitamos a realizar una nueva donación para seguir ayudando!");
        persistirYEnviar(notificacion, eventId, idDestinatarioOrigen, tipo);
    }

    @Override
    public void notificarAsignacionEntidad(String nombreEntidad, List<MedioDeContactoDto> contactos, String detalleDonacion) {
        notificarAsignacionEntidad(null, null, nombreEntidad, contactos, detalleDonacion);
    }

    @Override
    public void notificarAsignacionEntidad(Long idDestinatarioOrigen, String nombreEntidad,
                                           List<MedioDeContactoDto> contactos, String detalleDonacion) {
        notificarAsignacionEntidad(null, idDestinatarioOrigen, nombreEntidad, contactos, detalleDonacion);
    }

    @Override
    public void notificarAsignacionEntidad(UUID eventId, Long idDestinatarioOrigen, String nombreEntidad,
                                           List<MedioDeContactoDto> contactos, String detalleDonacion) {
        log.info("[Flujo 4] Procesando notificación de asignación para Entidad Beneficiaria '{}' (idDestinatarioOrigen={}, contactos={}).",
                nombreEntidad, idDestinatarioOrigen, contactos != null ? contactos.size() : 0);
        Notificacion notificacion = crearNotificacionBase(eventId, idDestinatarioOrigen, TipoDestinatario.ENTIDAD, nombreEntidad, contactos);
        notificacion.setMensaje("Se ha asignado una nueva donación para " + nombreEntidad + ": " + detalleDonacion + ".");

        PlantillaCanal plantilla = notificacion.getPlantillaCanal();
        Map<String, String> variables = plantilla.getVariables();
        variables.put("1", nombreEntidad);
        variables.put("2", detalleDonacion);
        plantilla.setNombrePlantilla("DONACION_ASIGNADA_ENTIDAD");

        persistirYEnviar(notificacion, eventId, idDestinatarioOrigen, TipoDestinatario.ENTIDAD);
        log.info("[Flujo 4] Notificación de asignación despachada a Entidad Beneficiaria '{}' (notificacionId={}).",
                nombreEntidad, notificacion.getId());
    }

    @Override
    public void notificarAsignacionDonante(String nombreDonante, List<MedioDeContactoDto> contactosDonante,
                                           String detalleDonacion, String nombreEntidad) {
        notificarAsignacionDonante(null, null, TipoDestinatario.PERSONA_FISICA, nombreDonante, contactosDonante,
                detalleDonacion, nombreEntidad);
    }

    @Override
    public void notificarAsignacionDonante(Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario, String nombreDonante,
                                           List<MedioDeContactoDto> contactosDonante, String detalleDonacion, String nombreEntidad) {
        notificarAsignacionDonante(null, idDestinatarioOrigen, tipoDestinatario, nombreDonante, contactosDonante,
                detalleDonacion, nombreEntidad);
    }

    @Override
    public void notificarAsignacionDonante(UUID eventId, Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario,
                                           String nombreDonante, List<MedioDeContactoDto> contactosDonante,
                                           String detalleDonacion, String nombreEntidad) {
        log.info("[Flujo 4] Procesando notificación de asignación para Persona Donante '{}' (idDestinatarioOrigen={}, entidadDestino='{}', contactos={}).",
                nombreDonante, idDestinatarioOrigen, nombreEntidad, contactosDonante != null ? contactosDonante.size() : 0);
        TipoDestinatario tipo = tipoDestinatario != null ? tipoDestinatario : TipoDestinatario.PERSONA_FISICA;
        Notificacion notificacion = crearNotificacionBase(eventId, idDestinatarioOrigen, tipo, nombreDonante, contactosDonante);
        notificacion.setMensaje("¡Buenas noticias, " + nombreDonante + "! Tu donación (" + detalleDonacion + ") ha sido asignada a " + nombreEntidad + ".");

        PlantillaCanal plantilla = notificacion.getPlantillaCanal();
        Map<String, String> variables = plantilla.getVariables();
        variables.put("1", nombreDonante);
        variables.put("2", detalleDonacion);
        variables.put("3", nombreEntidad);
        plantilla.setNombrePlantilla("DONACION_ASIGNADA_DONANTE");

        persistirYEnviar(notificacion, eventId, idDestinatarioOrigen, tipo);
        log.info("[Flujo 4] Notificación de asignación despachada a Persona Donante '{}' (notificacionId={}, entidadDestino='{}').",
                nombreDonante, notificacion.getId(), nombreEntidad);
    }

    @Override
    public void enviarNotificacionGeneral(String nombreDestinatario, List<MedioDeContactoDto> contactos, String mensaje) {
        enviarNotificacionGeneral(null, null, null, nombreDestinatario, contactos, mensaje);
    }

    @Override
    public void enviarNotificacionGeneral(Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario,
                                          String nombreDestinatario, List<MedioDeContactoDto> contactos, String mensaje) {
        enviarNotificacionGeneral(null, idDestinatarioOrigen, tipoDestinatario, nombreDestinatario, contactos, mensaje);
    }

    @Override
    public void enviarNotificacionGeneral(UUID eventId, Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario,
                                          String nombreDestinatario, List<MedioDeContactoDto> contactos, String mensaje) {
        Notificacion notificacion = crearNotificacionBase(eventId, idDestinatarioOrigen, tipoDestinatario, nombreDestinatario, contactos);
        notificacion.setMensaje(mensaje);
        persistirYEnviar(notificacion, eventId, idDestinatarioOrigen, tipoDestinatario);
    }

    @Override
    public void notifyTruckRoute(String name, List<MedioDeContactoDto> contacts, EventsTypeEnum routeStatus) {
        Notificacion notification = crearNotificacionBase(null, null, TipoDestinatario.PERSONA_FISICA, name, contacts);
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
        persistirYEnviar(notification, null, null, null);
    }

    @Override
    public void notificarAdministradores(String mensaje) {
        notificarAdministradores(null, mensaje);
    }

    @Override
    public void notificarAdministradores(UUID eventId, String mensaje) {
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
            notif.setEventId(eventId);
            notif.setDestinatario(admin);
            notif.setMensaje(mensaje);
            notif.registrarEvento(TipoDeEstado.CREADA);
            persistirYEnviar(notif, eventId, admin.getIdDestinatarioOrigen(), TipoDestinatario.ADMINISTRADOR);
        }
    }

    @Override
    public int reintentarErrores() {
        List<EntregaNotificacion> pendientes = entregaRepository
                .findByEstadoAndIntentosLessThan(EstadoEntrega.ERROR, maxIntentos);
        int reintentados = 0;
        for (EntregaNotificacion entrega : pendientes) {
            if (!entrega.puedeReintentarse(maxIntentos)) {
                continue;
            }
            Notificacion notificacion = entrega.getNotificacion();
            Notificador notificador = notificadores == null ? null : notificadores.stream()
                    .filter(candidato -> candidato.soporta(entrega.getTipoContacto()))
                    .findFirst()
                    .orElse(null);

            if (notificador == null) {
                entrega.registrarFallo("Sin notificador para " + entrega.getTipoContacto(),
                        proximoIntento(entrega.getIntentos()));
                notificacion.registrarEvento(TipoDeEstado.ERROR);
                entregaRepository.save(entrega);
                log.warn("[Flujo Resiliencia] [Scheduler] Sin notificador para {}; entregaId={} queda en ERROR.",
                        entrega.getTipoContacto(), entrega.getId());
                continue;
            }

            boolean exito = notificador.enviar(notificacion, entrega.getContacto());
            if (exito) {
                entrega.marcarEnviada();
                notificacion.registrarEvento(TipoDeEstado.ENVIADA);
                log.info("[Flujo Resiliencia] [Scheduler] Entrega recuperada: notificacionId={}, contacto='{}' via {}.",
                        notificacion.getId(), entrega.getContacto(), entrega.getTipoContacto());
            } else {
                entrega.registrarFallo("Fallo de canal " + entrega.getTipoContacto(), proximoIntento(entrega.getIntentos()));
                notificacion.registrarEvento(TipoDeEstado.ERROR);
                log.warn("[Flujo Resiliencia] [Scheduler] Reintento fallido: notificacionId={}, contacto='{}', intentos={}.",
                        notificacion.getId(), entrega.getContacto(), entrega.getIntentos());
            }
            entregaRepository.save(entrega);
            reintentados++;
        }
        return reintentados;
    }

    private void persistirYEnviar(Notificacion notificacion, UUID eventId, Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario) {
        if (notificacion.getEstadoNotificaciones().isEmpty()) {
            notificacion.registrarEvento(TipoDeEstado.CREADA);
        }

        String mensaje = notificacion.getMensaje();
        PlantillaCanal plantilla = notificacion.getPlantillaCanal();

        if (eventId != null) {
            Optional<Notificacion> existente = buscarExistente(eventId, idDestinatarioOrigen, tipoDestinatario, notificacion.getDestinatario());
            if (existente.isPresent()) {
                Notificacion previa = existente.get();
                if (previa.yaFueEnviada()) {
                    log.info("[Flujo Resiliencia] [Dedupe] Evento {} ya fue enviado a '{}'; se descarta.",
                            eventId, previa.getDestinatario() != null ? previa.getDestinatario().getNombreCompleto() : "destinatario");
                    return;
                }
                notificacion = previa;
                notificacion.setMensaje(mensaje);
                if (plantilla != null) {
                    notificacion.setPlantillaCanal(plantilla);
                }
                log.info("[Flujo Resiliencia] [Dedupe] Evento {} encontrado en estado {}; se reanuda el despacho.",
                        eventId, notificacion.obtenerUltimoEstado() != null ? notificacion.obtenerUltimoEstado().getTipo() : "SIN_ESTADO");
            } else {
                try {
                    repository.saveAndFlush(notificacion);
                } catch (DataIntegrityViolationException e) {
                    log.warn("[Flujo Resiliencia] [Dedupe] Evento {} insertado por otra instancia; se descarta el duplicado.", eventId);
                    return;
                }
            }
        } else {
            repository.saveAndFlush(notificacion);
        }

        if (notificadores != null && !notificadores.isEmpty()) {
            GestorNotificaciones gestorNotificaciones = new GestorNotificaciones(notificadores);
            gestorNotificaciones.despachadorDeNotificaciones(notificacion, mensaje);
        }
        repository.save(notificacion);
    }

    private Optional<Notificacion> buscarExistente(UUID eventId, Long idDestinatarioOrigen,
                                                   TipoDestinatario tipoDestinatario, Destinatario destinatario) {
        if (idDestinatarioOrigen != null && tipoDestinatario != null) {
            return repository.buscarPorEventoYDestinatario(eventId, idDestinatarioOrigen, tipoDestinatario);
        }
        if (destinatario != null && destinatario.getId() != null) {
            return repository.buscarPorEventoYDestinatarioId(eventId, destinatario.getId());
        }
        return Optional.empty();
    }

    private Notificacion crearNotificacionBase(UUID eventId, Long idDestinatarioOrigen, TipoDestinatario tipoDestinatario,
                                               String nombre, List<MedioDeContactoDto> contactosDto) {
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
        notificacion.setEventId(eventId);
        notificacion.setDestinatario(destinatario);
        notificacion.setEstadoNotificaciones(new ArrayList<>());

        PlantillaCanal plantilla = new PlantillaCanal();
        plantilla.setAsunto("Notificación de DonaTrack");
        plantilla.setRemitente("no-reply@donatrack.org");
        notificacion.setPlantillaCanal(plantilla);

        return notificacion;
    }

    private LocalDateTime proximoIntento(int intentos) {
        long factor = 1L << Math.min(Math.max(intentos, 0), 10);
        long esperaMs = Math.min(backoffBaseMs * factor, 3_600_000L);
        return AppClock.now().plus(Duration.ofMillis(esperaMs));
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
