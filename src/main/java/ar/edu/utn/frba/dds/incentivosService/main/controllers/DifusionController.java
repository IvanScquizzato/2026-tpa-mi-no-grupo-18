package ar.edu.utn.frba.dds.incentivosService.main.controllers;

import ar.edu.utn.frba.dds.incentivosService.main.dtos.InsigniaObtenidaRequest;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.difusion.MensajeDifusion;
import ar.edu.utn.frba.dds.incentivosService.main.repositories.MensajeDifusionRepository;
import ar.edu.utn.frba.dds.incentivosService.main.services.DifusionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/incentivos-service/difusion")
public class DifusionController {

  @Autowired
  private MensajeDifusionRepository repository;

  @Autowired
  private DifusionService difusionService;

  @PostMapping("/insignia")
  public void difundirInsignia(@RequestBody InsigniaObtenidaRequest insigniaObtenida) {
    MensajeDifusion mensajeDifusion = new MensajeDifusion(insigniaObtenida.nombreUsuario(),
        insigniaObtenida.nombreInsignia(), insigniaObtenida.tipoMision());
    repository.guardarMensaje(mensajeDifusion);

    difusionService.difundirMensajeObtencionInsignia(mensajeDifusion);
  }
}
