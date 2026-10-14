package ar.edu.utn.frba.dds.donaciones.main.controllers;

import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.NecesidadRequest;
import ar.edu.utn.frba.dds.donaciones.main.services.EntidadBeneficiariaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("donaciones-service/entidades-beneficiarias")
public class EntidadBeneficiariaController {

    private final EntidadBeneficiariaService entidadBeneficiariaService;

    public EntidadBeneficiariaController(EntidadBeneficiariaService entidadBeneficiariaService) {
        this.entidadBeneficiariaService = entidadBeneficiariaService;
    }

    @GetMapping
    public List<EntidadBeneficiariaResponse> obtenerTodasLasEntidadesBeneficiarias(
            @RequestParam(required = false) String busqueda,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String ubicacion,
            @RequestParam(required = false) String tipo) {
        return this.entidadBeneficiariaService.buscarConFiltros(busqueda, nombre, ubicacion, tipo);
    }

    @GetMapping("/{id}")
    public EntidadBeneficiariaResponse obtenerEntidadPorId(@PathVariable Long id) {
        return this.entidadBeneficiariaService.findById(id);
    }

    @PutMapping("/{id}")
    public EntidadBeneficiariaResponse actualizarEntidadBeneficiaria(@PathVariable Long id, @RequestBody EntidadBeneficiariaRequest request) {
        return this.entidadBeneficiariaService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public void eliminarEntidadBeneficiaria(@PathVariable Long id) {
        this.entidadBeneficiariaService.eliminar(id);
    }

    @PostMapping
    public EntidadBeneficiariaResponse crearNuevaEntidadBeneficiaria(@RequestBody EntidadBeneficiariaRequest request) {
        return this.entidadBeneficiariaService.crear(request);
    }

    @PostMapping("/{id}/necesidades")
    public void agregarNecesidad(@PathVariable Long id, @RequestBody NecesidadRequest request) {
        this.entidadBeneficiariaService.agregarNecesidad(id, request);
    }

    @DeleteMapping("/{id}/necesidades/{idNecesidad}")
    public void eliminarNecesidad(@PathVariable Long id, @PathVariable Long idNecesidad) {
        this.entidadBeneficiariaService.eliminarNecesidad(id, idNecesidad);
    }

}
