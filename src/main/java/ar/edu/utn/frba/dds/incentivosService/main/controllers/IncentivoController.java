package ar.edu.utn.frba.dds.incentivosService.main.controllers;

import ar.edu.utn.frba.dds.incentivosService.main.dtos.InsigniaResponse;
import ar.edu.utn.frba.dds.incentivosService.main.dtos.MetricasUsuarioResponse;
import ar.edu.utn.frba.dds.incentivosService.main.dtos.MisionResponse;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.mision.Mision;
import ar.edu.utn.frba.dds.incentivosService.main.services.IncentivoService;
import org.springframework.web.bind.annotation.*;
import org.yaml.snakeyaml.util.Tuple;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/incentivos")
public class IncentivoController {
    private final IncentivoService incentivoService;

    public IncentivoController(IncentivoService incentivoService) {
        this.incentivoService = incentivoService;
    }

    @GetMapping("/{id}/metricas")
    public MetricasUsuarioResponse getMetricasDeActividad(
            @PathVariable Long id,
            // Fecha límite para realizar las métricas mensuales
            @RequestParam(name = "fechaLimite", required = false) String fechaLimite,
            // Comparar entre dos meses
            @RequestParam(name = "mesInicio", required = false) String mesInicio,
            @RequestParam(name = "mesFin", required = false) String mesFin
            // Comparar entre dos meses
        ) throws InterruptedException {
        YearMonth fechaParseada = fechaLimite != null ? YearMonth.parse(fechaLimite) : null;
        YearMonth mesInicioParseado = mesInicio != null ? YearMonth.parse(mesInicio) : null;
        YearMonth mesFinParseado = mesFin != null ? YearMonth.parse(mesFin) : null;
        return this.incentivoService.getMetricasUsuario(id, fechaParseada, mesInicioParseado, mesFinParseado);
    }

    @GetMapping("{id}/estadoGeneral")
    public void getEstadoGeneralSistema(@PathVariable Long id) {}

    @GetMapping("/{id}/misiones")
    public List<MisionResponse> getMisionesCompletadasParaDonante(@PathVariable Long id) {
        List<Mision> misiones = this.incentivoService.getMisionesCompletadasPorDonante(id);
        return misiones.stream().map(MisionResponse::from).toList();
    }

    @GetMapping("/{id}/insignias")
    public List<InsigniaResponse> getInsigniasDonante(@PathVariable Long id) {
        List<Insignia> insignias = this.incentivoService.getInsigniasDonante(id);
        return insignias.stream().map(InsigniaResponse::from).toList();
    }
}
