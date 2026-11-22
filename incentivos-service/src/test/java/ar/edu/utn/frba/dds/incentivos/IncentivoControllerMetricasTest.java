package ar.edu.utn.frba.dds.incentivos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.dds.common.security.Usuario;
import ar.edu.utn.frba.dds.incentivos.main.controllers.IncentivoController;
import ar.edu.utn.frba.dds.incentivos.main.dtos.MetricasUsuarioResponse;
import ar.edu.utn.frba.dds.incentivos.main.exceptions.UnauthorizedException;
import ar.edu.utn.frba.dds.incentivos.main.services.DonanteService;
import ar.edu.utn.frba.dds.incentivos.main.services.IncentivoService;
import java.lang.reflect.Method;
import java.time.YearMonth;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
class IncentivoControllerMetricasTest {

  @Mock
  private IncentivoService incentivoService;

  @Mock
  private DonanteService donanteService;

  @InjectMocks
  private IncentivoController incentivoController;

  private static Authentication autenticacion(Long idUsuarioAuth) {
    return new TestingAuthenticationToken(new Usuario("donante", idUsuarioAuth), null);
  }

  private static MetricasUsuarioResponse metricas() {
    return new MetricasUsuarioResponse(
        7,
        3,
        Map.of("2026-10", 7),
        Map.of("2026-09", 2, "2026-10", 7),
        4);
  }

  @Test
  @DisplayName("El donante puede consultar sus propias métricas")
  void propias() throws InterruptedException {
    when(donanteService.validarUsuarioDeDonante(1L, 10L)).thenReturn(true);
    when(incentivoService.getMetricasUsuario(1L, null, null, null)).thenReturn(metricas());

    MetricasUsuarioResponse response = incentivoController.getMetricasDeActividad(
        1L, null, null, null, autenticacion(10L));

    assertEquals(7, response.totalHistoricoDonaciones().intValue());
    verify(donanteService).validarUsuarioDeDonante(1L, 10L);
  }

  @Test
  @DisplayName("Otro donante no puede consultar métricas ajenas")
  void ajenas() throws InterruptedException {
    when(donanteService.validarUsuarioDeDonante(1L, 99L)).thenReturn(false);

    assertThrows(
        UnauthorizedException.class,
        () -> incentivoController.getMetricasDeActividad(1L, null, null, null, autenticacion(99L)));

    verify(incentivoService, never()).getMetricasUsuario(any(), any(), any(), any());
  }

  @Test
  @DisplayName("Parsea fecha límite y meses antes de llamar al service")
  void parseaPeriodos() throws InterruptedException {
    when(donanteService.validarUsuarioDeDonante(1L, 10L)).thenReturn(true);
    when(incentivoService.getMetricasUsuario(
        1L, YearMonth.of(2026, 8), YearMonth.of(2026, 9), YearMonth.of(2026, 10)))
        .thenReturn(metricas());

    incentivoController.getMetricasDeActividad(
        1L, "2026-08", "2026-09", "2026-10", autenticacion(10L));

    verify(incentivoService).getMetricasUsuario(
        1L, YearMonth.of(2026, 8), YearMonth.of(2026, 9), YearMonth.of(2026, 10));
  }

  @Test
  @DisplayName("El endpoint exige rol DONANTE y permiso VER_MIS_DONACIONES")
  void exigeRolYPermiso() throws NoSuchMethodException {
    Method method = IncentivoController.class.getMethod(
        "getMetricasDeActividad",
        Long.class,
        String.class,
        String.class,
        String.class,
        Authentication.class);

    PreAuthorize annotation = method.getAnnotation(PreAuthorize.class);

    assertNotNull(annotation);
    assertTrue(annotation.value().contains("DONANTE"));
    assertTrue(annotation.value().contains("VER_MIS_DONACIONES"));
  }
}
