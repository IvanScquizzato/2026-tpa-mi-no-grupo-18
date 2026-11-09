package ar.edu.utn.frba.dds.incentivos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.dds.incentivos.main.dtos.MetricasUsuarioResponse;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.services.DonacionService;
import ar.edu.utn.frba.dds.incentivos.main.services.DonanteService;
import ar.edu.utn.frba.dds.incentivos.main.services.RankingService;
import ar.edu.utn.frba.dds.incentivos.main.services.impl.IncentivoServiceImpl;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class IncetivosServiceImplTest {

    @Mock
    DonacionService donacionService;
    @Mock
    DonanteService donanteService;
    @Mock
    RankingService rankingService;
    @InjectMocks
    IncentivoServiceImpl service;

    @Test
    void getMetricas_conDonanteSinDonaciones_devuelveMetricasEnCero() {
        Donante donante = new Donante();
        donante.setDonaciones(List.of());
        // Arrange
        when(donanteService.findById(1L)).thenReturn(Optional.of(donante));
        when(rankingService.buscarPosicionDonanteEnRanking(1L)).thenReturn(0);

        // Act
        MetricasUsuarioResponse res = service.getMetricasUsuario(1L, null, null, null);

        // Assert
        assertEquals(0, res.totalHistoricoDonaciones());
        assertEquals(0, res.organizacionesQueAyudo());
        assertTrue(res.donacionesPorPeriodo().isEmpty());
    }

    @Test
    void getMetricas_conDonacionYRanking_retornaMetricasCalculadas() {
        // Arrange
        Donacion d1 = new Donacion();
        d1.setFechaDeCreacion(LocalDate.of(2026, 4, 15));
        d1.setCantidadDeBien(10.0);
        d1.setCategoria("Indumentaria");
        d1.setEntidadBeneficiariaId("Fundación X");
        d1.setFueRecibida(true);

        Donacion d2 = new Donacion();
        d2.setFechaDeCreacion(LocalDate.of(2026, 4, 20));
        d2.setCantidadDeBien(3.0);
        d2.setCategoria("Indumentaria");
        d2.setEntidadBeneficiariaId(null);
        d2.setFueRecibida(true);

        Donante donante = new Donante();
        donante.setDonaciones(List.of(d1, d2));

        when(donanteService.findById(1L)).thenReturn(Optional.of(donante));
        when(rankingService.buscarPosicionDonanteEnRanking(1L)).thenReturn(3);

        // Act
        MetricasUsuarioResponse res = service.getMetricasUsuario(1L, null, null, null);

        // Assert
        assertEquals(2, res.totalHistoricoDonaciones());
        assertEquals(3, res.posicionRanking());
    }
}
