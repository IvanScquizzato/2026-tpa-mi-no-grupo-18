package ar.edu.utn.frba.dds.incentivosService;

import ar.edu.utn.frba.dds.incentivosService.main.dtos.MetricasUsuarioResponse;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.Categoria;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donacion.Subcategoria;
import ar.edu.utn.frba.dds.incentivosService.main.services.DonacionService;
import ar.edu.utn.frba.dds.incentivosService.main.services.DonanteService;
import ar.edu.utn.frba.dds.incentivosService.main.services.RankingService;
import ar.edu.utn.frba.dds.incentivosService.main.services.impl.IncentivoServiceImpl;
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
        MetricasUsuarioResponse res = service.getMetricasUsuario(1l, null, null, null);

        // Assert
        assertEquals(0, res.totalHistoricoDonaciones());
        assertEquals(0, res.organizacionesQueAyudo());
        assertTrue(res.donacionesPorPeriodo().isEmpty());
    }

    @Test
    void getMetricas_conDonacionYRanking_retornaMetricasCalculadas() {
        // Arrange
        EntidadBeneficiaria eb = new EntidadBeneficiaria();
        eb.setRazonSocial("Fundación X");

        Categoria cat = new Categoria(); cat.setNombre("Indumentaria");
        Subcategoria sub = new Subcategoria(); sub.setNombre("Ropa"); sub.setCategoria(cat);

        Donacion d1 = new Donacion();
        d1.setFecha(LocalDate.of(2026, 4, 15));
        d1.setCantidadDeBien(10);
        d1.setSubcategoria(sub);
        d1.setEntidadBeneficiaria(eb);

        Donacion d2 = new Donacion();
        d2.setFecha(LocalDate.of(2026, 4, 20));
        d2.setCantidadDeBien(3);
        d2.setSubcategoria(sub);
        d2.setEntidadBeneficiaria(null);

        when(donacionService.findAllByUserId(1L)).thenReturn(List.of(d1, d2));
        when(rankingService.buscarPosicionDonanteEnRanking(1L)).thenReturn(3);

        // Act
        MetricasUsuarioResponse res = service.getMetricasUsuario(1L, null, null, null);

        // Assert
        assertEquals(2, res.totalHistoricoDonaciones());
        assertEquals(3, res.posicionRanking());
    }
}
