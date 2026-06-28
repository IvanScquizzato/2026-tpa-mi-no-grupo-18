package ar.edu.utn.frba.dds.incentivos;

import ar.edu.utn.frba.dds.incentivos.main.dtos.MetricasUsuarioResponse;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.services.DonacionService;
import ar.edu.utn.frba.dds.incentivos.main.services.DonanteService;
import ar.edu.utn.frba.dds.incentivos.main.services.RankingService;
import ar.edu.utn.frba.dds.incentivos.main.services.impl.IncentivoServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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
        // Arrange
        when(donacionService.findAllByUserId(1L)).thenReturn(List.of());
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
        d1.setFecha(LocalDate.of(2026, 4, 15));
        d1.setCantidadDeBien(10);
        d1.setCategoria("Indumentaria");
        d1.setNombreDeLaEntidadQueRecibe("Fundación X");

        Donacion d2 = new Donacion();
        d2.setFecha(LocalDate.of(2026, 4, 20));
        d2.setCantidadDeBien(3);
        d2.setCategoria("Indumentaria");
        d2.setNombreDeLaEntidadQueRecibe(null);

        when(donacionService.findAllByUserId(1L)).thenReturn(List.of(d1, d2));
        when(rankingService.buscarPosicionDonanteEnRanking(1L)).thenReturn(3);

        // Act
        MetricasUsuarioResponse res = service.getMetricasUsuario(1L, null, null, null);

        // Assert
        assertEquals(2, res.totalHistoricoDonaciones());
        assertEquals(3, res.posicionRanking());
    }
}
