package ar.edu.utn.frba.dds.incentivos.main.controllers;

import ar.edu.utn.frba.dds.incentivos.main.dtos.ActualizarDonacionRequest;
import ar.edu.utn.frba.dds.incentivos.main.dtos.CrearDonacionRequest;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.services.DonacionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController()
@RequestMapping("/donacion")
public class DonacionController {
    private final DonacionService donacionService;

    public DonacionController(DonacionService donacionService) {
        this.donacionService = donacionService;
    }

    @PostMapping("")
    public Donacion crearDonacion(@RequestBody CrearDonacionRequest donacionReq) {
        log.info("[Incentivos-Controller] POST /donacion recibido: idDonacion={}, idDonante={}, cantidad={}, subcat={}, cat={}",
                donacionReq.idDonacion(), donacionReq.idDonante(), donacionReq.CantidadDeBien(),
                donacionReq.subcategoria(), donacionReq.categoria());
        Donacion resultado = this.donacionService.agregarDonacion(donacionReq);
        log.info("[Incentivos-Controller] POST /donacion procesado con exito para idDonacion={}", donacionReq.idDonacion());
        return resultado;
    }

    @PutMapping("/{id}")
    public Donacion actualizarDonacion(@PathVariable("id") Long idDonacion, @RequestParam("nombreDeLaEntidad") String nombreDeLaEntidad) {
        log.info("[Incentivos-Controller] PUT /donacion/{} recibido: entidad={}", idDonacion, nombreDeLaEntidad);
        Donacion resultado = this.donacionService.actualizarDonacion(idDonacion, nombreDeLaEntidad);
        log.info("[Incentivos-Controller] PUT /donacion/{} procesado con exito", idDonacion);
        return resultado;
    }

    @PutMapping("")
    public Donacion actualizarDonacion(@RequestBody ActualizarDonacionRequest request) {
        log.info("[Incentivos-Controller] PUT /donacion recibido (body): idDonacion={}, entidad={}",
                request.idDonacion(), request.razonSocialEntidadBeficiaria());
        Donacion resultado = this.donacionService.actualizarDonacion(request.idDonacion(), request.razonSocialEntidadBeficiaria());
        log.info("[Incentivos-Controller] PUT /donacion procesado con exito para idDonacion={}", request.idDonacion());
        return resultado;
    }
}
