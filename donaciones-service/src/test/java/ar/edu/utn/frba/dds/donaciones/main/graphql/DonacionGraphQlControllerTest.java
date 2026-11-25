package ar.edu.utn.frba.dds.donaciones.main.graphql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.DonacionFiltro;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.TipoDeEstado;
import ar.edu.utn.frba.dds.donaciones.main.services.DonacionService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class DonacionGraphQlControllerTest {

  @Test
  @DisplayName("La query donaciones delega el filtro al servicio y devuelve su resultado")
  void delegaEnElServicio() {
    DonacionService servicio = Mockito.mock(DonacionService.class);
    DonacionFiltro filtro = new DonacionFiltro(1L, TipoDeEstado.ENTREGADA, null, null, null,
        null, null);
    DonacionResponse respuesta = new DonacionResponse(9L, List.of(), 0.0, "Arroz",
        TipoDeEstado.ENTREGADA, LocalDate.of(2026, 3, 10), null, null, null, null);
    when(servicio.obtenerDonacionesFiltradas(filtro)).thenReturn(List.of(respuesta));

    List<DonacionResponse> resultado = new DonacionGraphQlController(servicio).donaciones(filtro);

    assertEquals(List.of(respuesta), resultado);
    verify(servicio).obtenerDonacionesFiltradas(filtro);
  }
}
