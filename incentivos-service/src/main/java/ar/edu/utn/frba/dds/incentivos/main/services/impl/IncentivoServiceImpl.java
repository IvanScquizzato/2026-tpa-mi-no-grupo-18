package ar.edu.utn.frba.dds.incentivos.main.services.impl;

import ar.edu.utn.frba.dds.common.exceptions.BusinessException;
import ar.edu.utn.frba.dds.incentivos.main.dtos.MetricasUsuarioResponse;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.Mision;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionCompletada;
import ar.edu.utn.frba.dds.incentivos.main.services.DonacionService;
import ar.edu.utn.frba.dds.incentivos.main.services.DonanteService;
import ar.edu.utn.frba.dds.incentivos.main.services.IncentivoService;
import ar.edu.utn.frba.dds.incentivos.main.services.RankingService;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class IncentivoServiceImpl implements IncentivoService {
    private final DonacionService donacionService;
    private final DonanteService donanteService;
    private final RankingService rankingService;

    public IncentivoServiceImpl(DonacionService donacionService, DonanteService donanteService, RankingService rankingService) {
        this.donacionService = donacionService;
        this.donanteService = donanteService;
        this.rankingService = rankingService;
    }

    @Override
    public MetricasUsuarioResponse getMetricasUsuario(Long id, YearMonth fechaLimite, YearMonth mesInicio, YearMonth mesFin) {
        Donante donante = this.donanteService.findById(id).orElseThrow(() -> {
            log.warn("[Flujo 8] Donante no encontrado al calcular métricas de impacto: donanteId={}.", id);
            return new BusinessException("No existe ese donante");
        });

        Map<String, Number> donacionesPorPeriodo = this.donacionesPorPeriodo(donante, fechaLimite);

        Map<String, Number> comparacionDeMeses = mesInicio != null && mesFin != null ? this.compararMeses(donante, mesInicio, mesFin) : null;

        Number numeroTotalDeOrganizacionesQueAyudo = donante.getTotalEntidadesBeneficiariasQueRecibieron();

        Number posicionEnRankingDeDonantes = this.rankingService.buscarPosicionDonanteEnRanking(id);

        log.debug("[Flujo 8] Métricas calculadas para donanteId={} ('{}'): donaciones={}, periodosHistoricos={}, organizacionesAyudadas={}, posicionRanking={}.",
                id, donante.getNombreUsuario(), donante.getCantidadDonaciones(), donacionesPorPeriodo.size(),
                numeroTotalDeOrganizacionesQueAyudo, posicionEnRankingDeDonantes);
        return new MetricasUsuarioResponse(donante.getCantidadDonaciones(), posicionEnRankingDeDonantes, donacionesPorPeriodo, comparacionDeMeses, numeroTotalDeOrganizacionesQueAyudo);
    }

    @Override
    @Transactional
    public void reiniciarMisionesMensuales() {
        List<Donante> donantes = this.donanteService.findAll();
        YearMonth mesActual = YearMonth.now().minusMonths(1);
        int reiniciadas = 0;
        for (Donante donante : donantes) {
           Mision misionActual = donante.getMisionActual();
           if (misionActual != null && misionActual.esDeRacha()) {
               if (!donante.donoEnMes(mesActual)) {
                   donante.reiniciarMision();
                   this.donanteService.guardarDonante(donante);
                   reiniciadas++;
                   log.debug("[Flujo 8] Misión de racha reiniciada por falta de donación en {} para donanteId={} ('{}').",
                           mesActual, donante.getId(), donante.getNombreUsuario());
               }
           }
        }
        log.info("[Flujo 8] Evaluación mensual de misiones de racha completada (mesEvaluado={}): donantesEvaluados={}, misionesReiniciadas={}.",
                mesActual, donantes.size(), reiniciadas);
    }

    @Override
    public List<MisionCompletada> getMisionesCompletadasPorDonante(Long id) {
        Donante donante = this.donanteService.findById(id).orElseThrow();
        return donante.getMisionesCompletadas();
    }

    @Override
    public List<Insignia> getInsigniasDonante(Long id) {
        return this.donanteService.findById(id).orElseThrow().getInsignias();
    }

    @Override
    public Map<String, Number> donacionesPorPeriodo(Donante donante, YearMonth fechaLimite) {
        if (donante.getDonaciones() == null || donante.getDonaciones().isEmpty()) return Map.of();
        YearMonth inicio = YearMonth.from(donante.obtenerPrimeraDonacion().get().getFechaDeCreacion());
        YearMonth fin = this.menorYearMonth(YearMonth.from(donante.obtenerUltimaDonacion().get().getFechaDeCreacion()), fechaLimite);
        Map<String, Number> resultado = new TreeMap<>();
        YearMonth actual = inicio;
        while(actual.isBefore(fin) || actual.equals(fin)) {
            int count = donante.getDonacionesEnPeriodo(actual);
            resultado.put(actual.toString(), count);
            actual = actual.plusMonths(1);
        }
        return resultado;
    }
    private YearMonth menorYearMonth(YearMonth fecha1, YearMonth fecha2){
        if(fecha1 != null && fecha2 == null){
            return fecha1;
        }
        if(fecha1 == null && fecha2 != null){
            return fecha2;
        }
        if(fecha1 ==null && fecha2 == null){
            return null;
        }
        return fecha1.isAfter(fecha2) ? fecha2 : fecha1;
    }
    @Override
    public Map<String, Number> compararMeses(Donante donante, YearMonth mesInicio, YearMonth mesFin) {
        if (donante.getDonaciones().isEmpty()) return Map.of();
        int donacionesMesInicio = donante.getDonacionesEnPeriodo(mesInicio);
        int donacionesMesFin = donante.getDonacionesEnPeriodo(mesFin);
        Map<String, Number> resultado = new HashMap<>();
        resultado.put(mesInicio.toString(), donacionesMesInicio);
        resultado.put(mesFin.toString(), donacionesMesFin);
        return resultado;
    }
}
