package ar.edu.utn.frba.dds.incentivosService.main.controllers;

import ar.edu.utn.frba.dds.incentivosService.main.dtos.CrearDonanteRequest;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.categoriaDonante.FactoryCategoriaDonante;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.categoriaDonante.TipoCategoria;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivosService.main.services.DonanteService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;

@RestController()
@RequestMapping("/incentivos-service/donante")
public class DonanteController {
    private final DonanteService donanteService;

    public DonanteController(DonanteService donanteService) {
        this.donanteService = donanteService;
    }

    @PostMapping("")
    public Donante crearDonante(@RequestBody CrearDonanteRequest donante) {
        return donanteService.agregarDonante(donante);
    }
}
