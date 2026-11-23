package ar.edu.utn.frba.dds.incentivos.main.controllers;

import ar.edu.utn.frba.dds.incentivos.main.dtos.InsigniaObtenidaRequest;
import ar.edu.utn.frba.dds.incentivos.main.services.DifusionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/incentivos-service/difusion")
public class DifusionController {

  @Autowired
  private DifusionService difusionService;

  @PostMapping("/insignia")
  public void difundirInsignia(@RequestBody InsigniaObtenidaRequest insigniaObtenida) {
    log.info("[Flujo 8] Solicitud POST /incentivos-service/difusion/insignia recibida: usuario='{}', insignia='{}', tipoMision='{}'.",
        insigniaObtenida != null ? insigniaObtenida.nombreUsuario() : null,
        insigniaObtenida != null ? insigniaObtenida.nombreInsignia() : null,
        insigniaObtenida != null ? insigniaObtenida.tipoMision() : null);
    difusionService.difundirMensajeObtencionInsignia(insigniaObtenida);
  }
}
