package ar.edu.utn.frba.dds.front_end_app.controllers;

import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import ar.edu.utn.frba.dds.front_end_app.dto.ImpactoVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.MetricasResponse;
import ar.edu.utn.frba.dds.front_end_app.exceptions.BackendNoDisponibleException;
import ar.edu.utn.frba.dds.front_end_app.services.IdentidadService;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.DonacionApiService;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.EntidadBeneficiariaApiService;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.incentivos.IncentivosApiService;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Method;
import java.time.YearMonth;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.Model;

class PersonaDonanteImpactoControllerTest {

  private IdentidadService identidadService;
  private IncentivosApiService incentivosApiService;
  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    identidadService = Mockito.mock(IdentidadService.class);
    DonacionApiService donacionApiService = Mockito.mock(DonacionApiService.class);
    incentivosApiService = Mockito.mock(IncentivosApiService.class);
    EntidadBeneficiariaApiService entidadApiService =
        Mockito.mock(EntidadBeneficiariaApiService.class);

    mockMvc = MockMvcBuilders.standaloneSetup(new PersonaDonanteController(
            identidadService,
            donacionApiService,
            incentivosApiService,
            entidadApiService))
        .setViewResolvers((viewName, locale) -> (model, request, response) -> {
        })
        .build();
  }

  @Test
  @DisplayName("Con sesión: carga las métricas y muestra Mi impacto")
  void conSesion() throws Exception {
    MockHttpSession session = new MockHttpSession();
    when(identidadService.donanteIdActual(session)).thenReturn(5L);
    when(incentivosApiService.obtenerMetricas(
        eq(5L), any(YearMonth.class), any(YearMonth.class)))
        .thenReturn(new MetricasResponse(
            7,
            3,
            Map.of("2026-10", 7),
            Map.of("2026-09", 2, "2026-10", 7),
            4));

    MvcResult result = mockMvc.perform(get("/personaDonante/impacto").session(session))
        .andExpect(status().isOk())
        .andExpect(view().name("personaDonante/impacto"))
        .andExpect(model().attribute("errorCarga", false))
        .andExpect(model().attributeExists("impacto"))
        .andReturn();

    ImpactoVistaDto vista =
        (ImpactoVistaDto) result.getModelAndView().getModel().get("impacto");
    assertEquals(7, vista.totalHistoricoDonaciones());
    assertEquals(4, vista.organizacionesAyudadas());
    assertEquals("Último ranking", vista.etiquetaRanking());
    assertEquals(1, vista.periodos().size());

    ArgumentCaptor<YearMonth> inicio = ArgumentCaptor.forClass(YearMonth.class);
    ArgumentCaptor<YearMonth> fin = ArgumentCaptor.forClass(YearMonth.class);
    verify(incentivosApiService).obtenerMetricas(eq(5L), inicio.capture(), fin.capture());
    assertEquals(YearMonth.now().minusMonths(1), inicio.getValue());
    assertEquals(YearMonth.now(), fin.getValue());
  }

  @Test
  @DisplayName("Sin sesión: redirige a login")
  void sinSesion() throws Exception {
    when(identidadService.donanteIdActual(any())).thenReturn(null);

    mockMvc.perform(get("/personaDonante/impacto"))
        .andExpect(view().name("redirect:/login"));
  }

  @Test
  @DisplayName("Backend caído: error sin datos ficticios")
  void backendCaido() throws Exception {
    MockHttpSession session = new MockHttpSession();
    when(identidadService.donanteIdActual(session)).thenReturn(5L);
    when(incentivosApiService.obtenerMetricas(eq(5L), any(), any()))
        .thenThrow(new BackendNoDisponibleException(
            "incentivos-service", new RuntimeException("down")));

    mockMvc.perform(get("/personaDonante/impacto").session(session))
        .andExpect(status().isOk())
        .andExpect(view().name("personaDonante/impacto"))
        .andExpect(model().attribute("errorCarga", true))
        .andExpect(model().attribute("impacto", nullValue()));
  }

  @Test
  @DisplayName("La vista exige permiso VER_MIS_DONACIONES")
  void exigePermiso() throws NoSuchMethodException {
    Method method = PersonaDonanteController.class.getMethod(
        "impacto", Model.class, HttpSession.class);

    PreAuthorize annotation = method.getAnnotation(PreAuthorize.class);

    assertNotNull(annotation);
    assertTrue(annotation.value().contains("VER_MIS_DONACIONES"));
  }
}
