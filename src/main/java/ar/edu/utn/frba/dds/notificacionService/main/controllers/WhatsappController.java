package ar.edu.utn.frba.dds.notificacionService.main.controllers;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;
import ar.edu.utn.frba.dds.notificacionService.main.services.WhatsappService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/whatsapp")
public class WhatsappController {

  @Autowired
  private WhatsappService whatsappService;

  @PostMapping("/enviar")
  public String enviarWhatsapp(@RequestBody Notificacion notificacion, @RequestParam String contacto) {
    whatsappService.enviarWhatsapp(notificacion, contacto);
    return "WhatsApp enviado (o simulado) a " + contacto;
  }
}
