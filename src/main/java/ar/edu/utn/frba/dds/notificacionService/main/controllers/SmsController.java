package ar.edu.utn.frba.dds.notificacionService.main.controllers;

import ar.edu.utn.frba.dds.notificacionService.main.modelsEntities.notificacion.Notificacion;
import ar.edu.utn.frba.dds.notificacionService.main.services.SmsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sms")
public class SmsController {

  @Autowired
  private SmsService smsService;

  @PostMapping("/enviar")
  public String enviarSms(@RequestBody Notificacion notificacion, @RequestParam String contacto) {
    smsService.enviarSms(notificacion, contacto);
    return "SMS enviado (o simulado) a " + contacto;
  }
}
