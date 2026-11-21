package ar.edu.utn.frba.dds.front_end_app.services.back_services.incentivos;

import ar.edu.utn.frba.dds.front_end_app.dto.MetricasResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.ranking.GenerarRankingRequestDto;
import ar.edu.utn.frba.dds.front_end_app.dto.ranking.RankingResponseDto;
import ar.edu.utn.frba.dds.front_end_app.exceptions.BackendNoDisponibleException;
import ar.edu.utn.frba.dds.front_end_app.services.internal.WebApiCallerService;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IncentivosApiServiceTest {

  private static final String BASE = "http://incentivos";
  private static final String URL = BASE + "/ranking/generar";

  private WebApiCallerService webApiCaller;
  private IncentivosApiService incentivosApiService;

  @BeforeEach
  void setUp() {
    webApiCaller = Mockito.mock(WebApiCallerService.class);
    incentivosApiService = new IncentivosApiService(BASE, webApiCaller);
  }

  @Test
  @DisplayName("generarRanking hace POST con mes y año y devuelve la respuesta")
  void generarRankingHacePostConPeriodo() {
    RankingResponseDto response = new RankingResponseDto(
        1L, 10, 2026, LocalDate.of(2026, 10, 1), List.of(), 0);
    when(webApiCaller.post(eq(URL), any(GenerarRankingRequestDto.class), eq(RankingResponseDto.class)))
        .thenReturn(response);

    RankingResponseDto result = incentivosApiService.generarRanking(10, 2026);

    assertNotNull(result);
    assertEquals(10, result.mes());
    assertEquals(2026, result.anio());

    ArgumentCaptor<GenerarRankingRequestDto> captor = ArgumentCaptor.forClass(GenerarRankingRequestDto.class);
    verify(webApiCaller).post(eq(URL), captor.capture(), eq(RankingResponseDto.class));
    assertEquals(10, captor.getValue().mes());
    assertEquals(2026, captor.getValue().anio());
  }

  @Test
  @DisplayName("generarRanking devuelve null si el backend falla")
  void generarRankingDevuelveNullSiFalla() {
    when(webApiCaller.post(eq(URL), any(GenerarRankingRequestDto.class), eq(RankingResponseDto.class)))
        .thenThrow(new RuntimeException("incentivos caído"));

    assertNull(incentivosApiService.generarRanking(10, 2026));
  }

  @Test
  @DisplayName("obtenerMetricas arma la URL con mesInicio y mesFin")
  void obtenerMetricasConPeriodos() {
    MetricasResponse response = new MetricasResponse(
        3, 2, Map.of("2026-10", 3), Map.of(), 1);
    String url = BASE + "/incentivos/7/metricas?mesInicio=2026-09&mesFin=2026-10";
    when(webApiCaller.get(eq(url), eq(MetricasResponse.class))).thenReturn(response);

    MetricasResponse result = incentivosApiService.obtenerMetricas(
        7L, YearMonth.of(2026, 9), YearMonth.of(2026, 10));

    assertEquals(response, result);
    verify(webApiCaller).get(eq(url), eq(MetricasResponse.class));
  }

  @Test
  @DisplayName("obtenerMetricas sin períodos no agrega query params")
  void obtenerMetricasSinPeriodos() {
    MetricasResponse response = new MetricasResponse(
        0, 0, Map.of(), Map.of(), 0);
    String url = BASE + "/incentivos/7/metricas";
    when(webApiCaller.get(eq(url), eq(MetricasResponse.class))).thenReturn(response);

    MetricasResponse result = incentivosApiService.obtenerMetricas(7L, null, null);

    assertEquals(response, result);
    verify(webApiCaller).get(eq(url), eq(MetricasResponse.class));
  }

  @Test
  @DisplayName("obtenerMetricas falla de forma explícita si el backend no responde")
  void obtenerMetricasFalla() {
    when(webApiCaller.get(any(String.class), eq(MetricasResponse.class)))
        .thenThrow(new RuntimeException("incentivos caído"));

    assertThrows(
        BackendNoDisponibleException.class,
        () -> incentivosApiService.obtenerMetricas(7L, null, null));
  }

  @Test
  @DisplayName("obtenerMetricas falla si la respuesta viene vacía")
  void obtenerMetricasRespuestaVacia() {
    when(webApiCaller.get(any(String.class), eq(MetricasResponse.class))).thenReturn(null);

    assertThrows(
        BackendNoDisponibleException.class,
        () -> incentivosApiService.obtenerMetricas(7L, null, null));
  }
}
