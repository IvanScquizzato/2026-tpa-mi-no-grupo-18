package ar.edu.utn.frba.dds.front_end_app.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import ar.edu.utn.frba.dds.front_end_app.dto.CategoriaDonanteDto;
import ar.edu.utn.frba.dds.front_end_app.dto.IncentivosVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.InsigniaVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.MisionVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.PublicacionVistaDto;
import ar.edu.utn.frba.dds.front_end_app.exceptions.BackendNoDisponibleException;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.incentivos.IncentivosApiService;
import java.util.List;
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

/** Contrato del fragmento SSR que refresca la vista de Incentivos sin recargar. */
@SpringBootTest
@AutoConfigureMockMvc
class IncentivosContenidoTest {

  private static final String FRAGMENTO = "personaDonante/incentivos :: contenidoIncentivos";

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private IncentivosApiService incentivosApiService;

  @Test
  @DisplayName("Devuelve el fragmento con categoría, misión e insignias reales")
  void devuelveFragmentoConDatos() throws Exception {
    when(incentivosApiService.obtenerIncentivos(5L)).thenReturn(vista());

    mockMvc.perform(get("/personaDonante/incentivos/contenido").session(sesionDonante(true)))
        .andExpect(status().isOk())
        .andExpect(view().name(FRAGMENTO))
        .andExpect(content().string(containsString("id=\"contenidoIncentivos\"")))
        .andExpect(content().string(containsString("Sostenedor")))
        .andExpect(content().string(containsString("Racha solidaria")))
        .andExpect(content().string(containsString("Donante constante")))
        .andExpect(content().string(containsString("Publicado")))
        .andExpect(content().string(containsString("https://t.me/c/1/2")))
        .andExpect(content().string(containsString("2/2 obtenidas")))
        .andExpect(content().string(not(containsString("<html"))))
        .andExpect(content().string(not(containsString("id=\"botonActualizarIncentivos\""))));
  }

  @Test
  @DisplayName("Backend caído: 503 sin cuerpo, la página conserva su contenido")
  void backendCaidoDevuelve503() throws Exception {
    when(incentivosApiService.obtenerIncentivos(5L))
        .thenThrow(new BackendNoDisponibleException("incentivos-service", new RuntimeException("down")));

    mockMvc.perform(get("/personaDonante/incentivos/contenido").session(sesionDonante(true)))
        .andExpect(status().isServiceUnavailable())
        .andExpect(content().string(""));
  }

  @Test
  @DisplayName("Sin permiso no expone el fragmento de incentivos")
  void sinPermisoNoExponeElFragmento() throws Exception {
    mockMvc.perform(get("/personaDonante/incentivos/contenido").session(sesionDonante(false)))
        .andExpect(status().is3xxRedirection());

    verifyNoInteractions(incentivosApiService);
  }

  private static IncentivosVistaDto vista() {
    return new IncentivosVistaDto(
        List.of(
            new CategoriaDonanteDto("Colaborador", "fa-seedling", "verde", true, false),
            new CategoriaDonanteDto("Sostenedor", "fa-hand-holding-heart", "teal", false, true)),
        "Sostenedor",
        null,
        0,
        List.of("Todas", "Colaborador", "Sostenedor"),
        List.of(new MisionVistaDto(
            null, "Racha solidaria", "Doná durante 4 meses consecutivos.",
            "Sostenedor", null, 2, 4, 50, "EN_PROGRESO", "Donante constante", null)),
        List.of(
            new InsigniaVistaDto(1L, "Donante constante", "Cuatro meses seguidos.",
                "fa-fire", "naranja", true, true,
                new PublicacionVistaDto("ENVIADA", 1, "https://t.me/c/1/2", null)),
            new InsigniaVistaDto(2L, "Donador extraordinario", "Cuarenta necesidades.",
                "fa-star", "teal", true, true)),
        2,
        2);
  }

  private static MockHttpSession sesionDonante(boolean conPermisoIncentivos) {
    SecurityContext context = SecurityContextHolder.createEmptyContext();
    context.setAuthentication(new UsernamePasswordAuthenticationToken(
        "donante",
        "n/a",
        conPermisoIncentivos
            ? List.of(
                new SimpleGrantedAuthority("ROLE_DONANTE"),
                new SimpleGrantedAuthority("VER_MIS_INCENTIVOS"))
            : List.of(new SimpleGrantedAuthority("ROLE_DONANTE"))));

    MockHttpSession session = new MockHttpSession();
    session.setAttribute("SPRING_SECURITY_CONTEXT", context);
    session.setAttribute("idDonante", 5L);
    return session;
  }
}
