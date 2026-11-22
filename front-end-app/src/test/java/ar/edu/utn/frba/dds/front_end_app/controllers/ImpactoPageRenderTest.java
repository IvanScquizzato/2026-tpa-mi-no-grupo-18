package ar.edu.utn.frba.dds.front_end_app.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import ar.edu.utn.frba.dds.front_end_app.dto.MetricasResponse;
import ar.edu.utn.frba.dds.front_end_app.exceptions.BackendNoDisponibleException;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.incentivos.IncentivosApiService;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ImpactoPageRenderTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private IncentivosApiService incentivosApiService;

  private static MockHttpSession sesionDonante() {
    SecurityContext context = SecurityContextHolder.createEmptyContext();
    context.setAuthentication(new UsernamePasswordAuthenticationToken(
        "donante",
        "n/a",
        List.of(
            new SimpleGrantedAuthority("ROLE_DONANTE"),
            new SimpleGrantedAuthority("VER_MIS_DONACIONES"))));

    MockHttpSession session = new MockHttpSession();
    session.setAttribute("SPRING_SECURITY_CONTEXT", context);
    session.setAttribute("idDonante", 5L);
    return session;
  }

  @Test
  @DisplayName("Renderiza KPIs, gráfico y enlace a Incentivos con datos")
  void renderizaConDatos() throws Exception {
    when(incentivosApiService.obtenerMetricas(eq(5L), any(YearMonth.class), any(YearMonth.class)))
        .thenReturn(new MetricasResponse(
            7,
            3,
            Map.of("2026-08", 2, "2026-09", 0, "2026-10", 7),
            Map.of("2026-09", 0, "2026-10", 7),
            4));

    mockMvc.perform(get("/personaDonante/impacto").session(sesionDonante()))
        .andExpect(status().isOk())
        .andExpect(view().name("personaDonante/impacto"))
        .andExpect(content().string(containsString("Donaciones efectivizadas")))
        .andExpect(content().string(containsString("Organizaciones ayudadas")))
        .andExpect(content().string(containsString("Último ranking")))
        .andExpect(content().string(containsString("graficoImpacto")))
        .andExpect(content().string(containsString("Ir a Incentivos")))
        .andExpect(content().string(containsString("window.datosImpacto")))
        .andExpect(content().string(containsString("\"periodo\":\"2026-10\"")))
        .andExpect(content().string(containsString("\"cantidad\":7")))
        .andExpect(content().string(containsString("Mi impacto")))
        .andExpect(content().string(containsString("enlaceNavegacionActivo")));
  }

  @Test
  @DisplayName("Renderiza el estado vacío y Sin ranking sin datos")
  void renderizaSinDatos() throws Exception {
    when(incentivosApiService.obtenerMetricas(eq(5L), any(YearMonth.class), any(YearMonth.class)))
        .thenReturn(new MetricasResponse(0, 0, Map.of(), Map.of(), 0));

    mockMvc.perform(get("/personaDonante/impacto").session(sesionDonante()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Todavía no hay donaciones efectivizadas para graficar")))
        .andExpect(content().string(containsString("Sin ranking")));
  }

  @Test
  @DisplayName("Backend caído: error sin tarjetas con datos ficticios")
  void renderizaError() throws Exception {
    when(incentivosApiService.obtenerMetricas(eq(5L), any(YearMonth.class), any(YearMonth.class)))
        .thenThrow(new BackendNoDisponibleException(
            "incentivos-service", new RuntimeException("down")));

    mockMvc.perform(get("/personaDonante/impacto").session(sesionDonante()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("No pudimos cargar tus métricas")))
        .andExpect(content().string(not(containsString("Donaciones efectivizadas"))));
  }
}
