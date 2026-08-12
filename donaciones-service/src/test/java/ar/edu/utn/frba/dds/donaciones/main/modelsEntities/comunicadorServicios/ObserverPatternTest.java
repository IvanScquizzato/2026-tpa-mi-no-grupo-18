package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.comunicadorServicios;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.comunicadorServicios.observadores.ObservadorIncentivos;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.comunicadorServicios.observadores.ObservadorLogistica;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.comunicadorServicios.observadores.adapters.IncentivosAdapter;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.comunicadorServicios.observadores.adapters.LogisticaAdapter;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.*;

class ObserverPatternTest {

    private LogisticaAdapter logisticaAdapterMock;
    private IncentivosAdapter incentivosAdapterMock;
    private ObservadorLogistica logisticaObserver;
    private ObservadorIncentivos incentivosObserver;
    private PublicadorDonacionAsignada subject;

    private Donacion donacionMock;
    private Necesidad necesidadMock;
    private EntidadBeneficiaria entidadBeneficiariaMock;

    @BeforeEach
    void setUp() {
        logisticaAdapterMock = mock(LogisticaAdapter.class);
        incentivosAdapterMock = mock(IncentivosAdapter.class);

        logisticaObserver = new ObservadorLogistica(logisticaAdapterMock);
        incentivosObserver = new ObservadorIncentivos(incentivosAdapterMock);

        subject = new PublicadorDonacionAsignada(List.of(logisticaObserver, incentivosObserver));

        donacionMock = mock(Donacion.class);
        necesidadMock = mock(Necesidad.class);
        entidadBeneficiariaMock = mock(EntidadBeneficiaria.class);

        when(donacionMock.getId()).thenReturn(100L);
        when(necesidadMock.getEntidadBeneficiaria()).thenReturn(entidadBeneficiariaMock);
        when(entidadBeneficiariaMock.getRazonSocial()).thenReturn("Comedor Sol");
    }

    @Test
    @DisplayName("PublicadorDonacionAsignada debe notificar a todos los observadores registrados")
    void testNotificarObservadores() {
        // Act
        subject.donacionAsignada(donacionMock, necesidadMock);

        // Assert
        verify(logisticaAdapterMock, times(1)).donacionAsignada(any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
        verify(incentivosAdapterMock, times(1)).donacionAsignada(100L, "Comedor Sol");
    }

    @Test
    @DisplayName("Si un observador falla con excepción, los demás observadores deben ser notificados de todos modos")
    void testAislamientoDeErroresEnObservadores() {
        // Arrange: Logística falla
        doThrow(new RuntimeException("Error en red con Logística"))
                .when(logisticaAdapterMock).donacionAsignada(any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        // Act
        subject.donacionAsignada(donacionMock, necesidadMock);

        // Assert: Logística intentó ejecutarse e Incentivos se ejecutó correctamente sin ser interrumpido
        verify(logisticaAdapterMock, times(1)).donacionAsignada(any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
        verify(incentivosAdapterMock, times(1)).donacionAsignada(100L, "Comedor Sol");
    }
}

