package ar.edu.utn.frba.dds.incentivos.main.controllers;

import ar.edu.utn.frba.dds.incentivos.main.dtos.ActualizarDonacionRequest;
import ar.edu.utn.frba.dds.incentivos.main.dtos.CrearDonacionRequest;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.services.DonacionService;
import org.springframework.web.bind.annotation.*;

@RestController()
@RequestMapping("/donacion")
public class DonacionController {
    private final DonacionService donacionService;

    public DonacionController(DonacionService donacionService) {
        this.donacionService = donacionService;
    }

    @PostMapping("")
    public Donacion crearDonacion(@RequestBody CrearDonacionRequest donacionReq) {
        return this.donacionService.agregarDonacion(donacionReq);
    }

    @PutMapping("/{id}")
    public Donacion actualizarDonacion(@PathVariable("id") Long idDonacion, @RequestParam("nombreDeLaEntidad") String nombreDeLaEntidad) {
        return this.donacionService.actualizarDonacion(idDonacion, nombreDeLaEntidad);
    }

    @PutMapping("")
    public Donacion actualizarDonacion(@RequestBody ActualizarDonacionRequest request) {
        return this.donacionService.actualizarDonacion(request.idDonacion(), request.razonSocialEntidadBeficiaria());
    }
}
