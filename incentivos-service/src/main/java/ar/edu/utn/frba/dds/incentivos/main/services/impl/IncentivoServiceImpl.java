package ar.edu.utn.frba.dds.incentivos.main.services.impl;

import ar.edu.utn.frba.dds.incentivos.main.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dds.incentivos.main.dtos.MetricasUsuarioResponse;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.Mision;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionCompletada;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionRacha;
import ar.edu.utn.frba.dds.incentivos.main.services.DonacionService;
import ar.edu.utn.frba.dds.incentivos.main.services.DonanteService;
import ar.edu.utn.frba.dds.incentivos.main.services.IncentivoService;
import ar.edu.utn.frba.dds.incentivos.main.services.RankingService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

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
        List<Donacion> donacionesHistoricas = this.donacionService.findAllByUserId(id);
        Number cantidadDeDonacionesHistoricas = donacionesHistoricas.size();
        Map<String, Number> donacionesPorPeriodo = this.donacionesPorPeriodo(donacionesHistoricas, fechaLimite);
        Map<String, Number> comparacionDeMeses = mesInicio != null && mesFin != null ? this.compararMeses(donacionesHistoricas, mesInicio, mesFin) : null;
        Number numeroTotalDeOrganizacionesQueAyudo = (int) donacionesHistoricas.stream()
                .map(Donacion::getNombreDeLaEntidadQueRecibe)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .count();
        Number posicionEnRankingDeDonantes = this.rankingService.buscarPosicionDonanteEnRanking(id);
        return new MetricasUsuarioResponse(cantidadDeDonacionesHistoricas, posicionEnRankingDeDonantes, donacionesPorPeriodo, comparacionDeMeses, numeroTotalDeOrganizacionesQueAyudo);
    }

    @Override
    @Scheduled(cron = "* * * 1 * ?") // corresponde al 1 a las 00:00
    public void reiniciarMisionesMensuales() {
        List<Donante> donantes = this.donanteService.findAll();
        YearMonth mesActual = YearMonth.now().minusMonths(1);
        for (Donante donante : donantes) {
           Mision misionActual = donante.getMisionActual();
           if (misionActual instanceof MisionRacha) {
               boolean donoEsteMes = donante.getDonaciones().stream().anyMatch( donacion -> YearMonth.from(donacion.getFecha()).equals(mesActual));
               if (!donoEsteMes) {
                   donante.setFechaInicioMisionActual(LocalDate.now());
                   donante.setProgresoMisionActual(misionActual.calcularProgreso(donante));
                   this.donanteService.guardarDonante(donante);
               }
           }
        }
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
    public Map<String, Number> donacionesPorPeriodo(List<Donacion> donaciones, YearMonth fechaLimite) {
        if (donaciones == null || donaciones.isEmpty()) return Map.of();
        YearMonth inicio = donaciones.stream().map(Donacion::getFecha).min(LocalDate::compareTo).map(YearMonth::from).orElse(YearMonth.now());
        YearMonth fin = donaciones.stream().map(Donacion::getFecha).max(LocalDate::compareTo).map(YearMonth::from).orElse(YearMonth.now());
        Map<String, Number> resultado = new TreeMap<>();
        YearMonth actual = inicio;
        while(actual.isBefore(fin) || actual.equals(fin)) {
            YearMonth finalActual = actual;
            int count = (int) donaciones.stream().filter(donacion -> YearMonth.from(donacion.getFecha()).equals(finalActual)).count();
            resultado.put(actual.toString(), count);
            actual = actual.plusMonths(1);
        }
        return resultado;
    }

    @Override
    public Map<String, Number> compararMeses(List<Donacion> donaciones, YearMonth mesInicio, YearMonth mesFin) {
        if (donaciones.isEmpty()) return Map.of();
        int donacionesMesInicio = (int) donaciones.stream().filter( donacion -> YearMonth.from(donacion.getFecha()).equals(mesInicio)).count();
        int donacionesMesFin = (int) donaciones.stream().filter( donacion -> YearMonth.from(donacion.getFecha()).equals(mesFin)).count();
        Map<String, Number> resultado = new HashMap<>();
        resultado.put(mesInicio.toString(), donacionesMesInicio);
        resultado.put(mesFin.toString(), donacionesMesFin);
        return resultado;
    }

    @Override
    @Scheduled(cron = "* * * 1 * ?")
    public void generarRanking() {
        this.rankingService.generarRanking();
    }
}
