package ar.edu.utn.frba.dds.notificacionService.main.controllers;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;
import ar.edu.utn.frba.dds.notificacionService.main.services.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/email")
public class EmailController {

  @Autowired
  private EmailService emailService;

  @PostMapping("/enviar")
  public String enviarEmail(@RequestBody Notificacion notificacion, @RequestParam String contacto) {
    emailService.enviarEmail(notificacion, contacto);
    return "Email enviado (o simulado) a " + contacto;
  }
}
