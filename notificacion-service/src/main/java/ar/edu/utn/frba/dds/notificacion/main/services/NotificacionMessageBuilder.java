package ar.edu.utn.frba.dds.notificacion.main.services;

import ar.edu.utn.frba.dds.common.messaging.NotificationDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

@Component
public class NotificacionMessageBuilder {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Value("${app.base-url:http://localhost:8085}")
    private String baseUrl;

    public String construirMensaje(NotificationDto evento) {
        if (evento == null || evento.eventsTypeEnum() == null) {
            return "Notificación de DonaTrack.";
        }

        String nombre = evento.nombreDestinatario() != null && !evento.nombreDestinatario().isBlank()
                ? evento.nombreDestinatario()
                : "usuario";

        String entidad = evento.nombreEntidad() != null && !evento.nombreEntidad().isBlank()
                ? evento.nombreEntidad()
                : "la entidad beneficiaria";

        String detalle = evento.detalleDonacion() != null && !evento.detalleDonacion().isBlank()
                ? evento.detalleDonacion()
                : "bienes donados";

        return switch (evento.eventsTypeEnum()) {
            case INACTIVIDAD ->
                    "Hola " + nombre + ", hace más de 20 días que no registrás interacción en la plataforma. ¡Te invitamos a realizar una nueva donación para seguir ayudando!";
            case ASIGNACION_ENTIDAD ->
                    "Se ha asignado una nueva donación para " + entidad + ": " + detalle + ".";
            case ASIGNACION_DONANTE ->
                    "¡Buenas noticias, " + nombre + "! Tu donación (" + detalle + ") ha sido asignada a " + entidad + ".";
            case MISION_COMPLETADA -> {
                String mision = evento.nombreMision() != null ? evento.nombreMision() : "asignada";
                yield "¡Felicitaciones " + nombre + "! Has completado la misión '" + mision + "'. ¡Gracias por tu compromiso!";
            }
            case CATEGORIA_COMPLETADA -> {
                String categoria = evento.nombreCategoria() != null ? evento.nombreCategoria() : "nueva";
                yield "¡Felicitaciones " + nombre + "! Has alcanzado la categoría: '" + categoria + "'.";
            }
            case INICIO_RUTA -> {
                String path = "ENTIDAD".equalsIgnoreCase(evento.tipoDestinatario())
                        ? "/entidadBeneficiaria/donacionesEnMovimiento"
                        : "/personaDonante/mapaDonaciones";
                String url = evento.urlSeguimiento();
                if (url == null || url.isBlank()) {
                    url = (baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl) + path;
                } else if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    String prefix = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
                    url = prefix + (url.startsWith("/") ? url : "/" + url);
                }
                yield "Tu donación está en camino. Podés seguir el recorrido en tiempo real aquí: " + url;
            }
            case ENTREGA_EXITO -> {
                String fechaHoraStr = evento.date() != null ? evento.date().format(FORMATTER) : "recientemente";
                String camion = evento.camionInfo() != null && !evento.camionInfo().isBlank() ? evento.camionInfo() : "asignado";
                yield "Comprobante de entrega: Tu donación (" + detalle + ") fue entregada con éxito a " + entidad +
                        " el " + fechaHoraStr + " por el camión " + camion + ".";
            }
            case ENTREGA_FALLIDA -> {
                String motivo = evento.motivoFalla() != null && !evento.motivoFalla().isBlank()
                        ? evento.motivoFalla()
                        : "inconveniente logístico";
                yield "Alerta de entrega: La entrega de la donación para " + entidad + " no pudo concretarse. Motivo: " +
                        motivo + ". El sistema evaluará una nueva planificación.";
            }
            case GENERAL -> evento.message() != null ? evento.message() : "Notificación general de DonaTrack.";
        };
    }
}
