package ar.edu.utn.frba.dds.incentivos.main.controllers;

import ar.edu.utn.frba.dds.incentivos.main.dtos.CrearDonacionRequest;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.services.DonacionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController()
@RequestMapping("/donacion")
public class DonacionController {
    private final DonacionService donacionService;

    public DonacionController(DonacionService donacionService) {
        this.donacionService = donacionService;
    }

    @PostMapping("")
    @PreAuthorize("hasRole('DONACIONES_SERVICE')")
    public Donacion crearDonacion(@RequestBody CrearDonacionRequest donacionReq) {
        long inicioMs = System.currentTimeMillis();
        log.info("[Flujo 3] [Incentivos-Controller] POST /donacion recibido: idDonacion={}, idDonante={}, cantidad={}, subcat={}, cat={}",
                donacionReq.idDonacion(), donacionReq.idDonante(), donacionReq.CantidadDeBien(),
                donacionReq.subcategoria(), donacionReq.categoria());
        Donacion resultado = this.donacionService.agregarDonacion(donacionReq);
        log.info("[Flujo 3] [Incentivos-Controller] POST /donacion procesado con éxito para idDonacion={} en {} ms",
                donacionReq.idDonacion(), System.currentTimeMillis() - inicioMs);
        return resultado;
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DONACIONES_SERVICE') or hasRole('LOGISTICA_SERVICE')")
    public Donacion marcarDonacionComoRecibida(@PathVariable("id") Long idDonacion, @RequestParam("nombreDeLaEntidad") String entidadId) {
        long inicioMs = System.currentTimeMillis();
        log.info("[Flujo 4] [Flujo 6] [Incentivos-Controller] PUT /donacion/{} recibido: entidad='{}'", idDonacion, entidadId);
        Donacion resultado = this.donacionService.marcarDonacionComoRecibida(idDonacion, entidadId);
        log.info("[Flujo 4] [Flujo 6] [Incentivos-Controller] PUT /donacion/{} procesado con éxito en {} ms",
                idDonacion, System.currentTimeMillis() - inicioMs);
        return resultado;
    }

}
