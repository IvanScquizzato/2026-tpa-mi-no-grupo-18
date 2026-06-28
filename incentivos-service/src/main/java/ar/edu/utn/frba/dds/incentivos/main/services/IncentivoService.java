package ar.edu.utn.frba.dds.incentivos.main.services;

import ar.edu.utn.frba.dds.incentivos.main.dtos.MetricasUsuarioResponse;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionCompletada;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public interface IncentivoService {
    MetricasUsuarioResponse getMetricasUsuario(Long id, YearMonth fechaLimite, YearMonth mesInicio, YearMonth mesFin);
    void reiniciarMisionesMensuales();
    List<MisionCompletada> getMisionesCompletadasPorDonante(Long id);
    List<Insignia> getInsigniasDonante(Long id);
    Map<String, Number> donacionesPorPeriodo(List<Donacion> donaciones, YearMonth fechaLimite);
    Map<String, Number> compararMeses(List<Donacion> donaciones, YearMonth mesInicio, YearMonth mesFin);
    void generarRanking();
}
