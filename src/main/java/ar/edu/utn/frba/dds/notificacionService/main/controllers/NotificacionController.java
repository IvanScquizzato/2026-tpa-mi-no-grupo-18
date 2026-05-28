package ar.edu.utn.frba.dds.notificacionService.main.controllers;

import ar.edu.utn.frba.dds.notificacionService.main.controllers.dtos.NotificacionRequestDto;
import ar.edu.utn.frba.dds.notificacionService.main.services.NotificacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notificaciones")
public class NotificacionController {

    @Autowired
    private NotificacionService notificacionService;

    @PostMapping("/enviar")
    public String enviarNotificacion(@RequestBody NotificacionRequestDto request) {
        notificacionService.enviarNotificacionGeneral(
                request.getNombreDestinatario(),
                request.getContactos(),
                request.getMensaje()
        );
        return "Notificación procesada correctamente para " + request.getNombreDestinatario();
    }
}
