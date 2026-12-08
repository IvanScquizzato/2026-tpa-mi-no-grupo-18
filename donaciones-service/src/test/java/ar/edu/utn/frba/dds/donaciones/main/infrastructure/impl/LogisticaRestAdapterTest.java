package ar.edu.utn.frba.dds.donaciones.main.infrastructure.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import ar.edu.utn.frba.dds.common.messaging.RestApiCallerService;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

class LogisticaRestAdapterTest {

  private RestApiCallerService restApiCallerService;
  private LogisticaRestAdapter adapter;

  @BeforeEach
  void setUp() {
    restApiCallerService = Mockito.mock(RestApiCallerService.class);
    adapter = new LogisticaRestAdapter(restApiCallerService, "http://test", 3, 0);
  }

  @Test
  @DisplayName("Reintenta tres veces ante 5xx y propaga la excepción")
  void test5xxReintenta() {
    doThrow(new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR))
        .when(restApiCallerService).post(anyString(), any(), eq(Void.class));

    assertThrows(HttpServerErrorException.class, this::enviarAsignacion);

    verify(restApiCallerService, times(3)).post(anyString(), any(), eq(Void.class));
  }

  @Test
  @DisplayName("No reintenta ante 4xx")
  void test4xxNoReintenta() {
    doThrow(new HttpClientErrorException(HttpStatus.BAD_REQUEST))
        .when(restApiCallerService).post(anyString(), any(), eq(Void.class));

    assertThrows(HttpClientErrorException.class, this::enviarAsignacion);

    verify(restApiCallerService, times(1)).post(anyString(), any(), eq(Void.class));
  }

  @Test
  @DisplayName("Reintenta tres veces ante conexión rechazada y propaga la excepción")
  void testConexionRechazadaReintenta() {
    doThrow(new ResourceAccessException("Connection refused"))
        .when(restApiCallerService).post(anyString(), any(), eq(Void.class));

    assertThrows(ResourceAccessException.class, this::enviarAsignacion);

    verify(restApiCallerService, times(3)).post(anyString(), any(), eq(Void.class));
  }

  @Test
  @DisplayName("Un 2xx hace un solo POST")
  void testExitoUnSoloPost() {
    assertDoesNotThrow(this::enviarAsignacion);

    verify(restApiCallerService, times(1)).post(anyString(), any(), eq(Void.class));
  }

  private void enviarAsignacion() {
    adapter.donacionAsignada(
        1L,
        2L,
        "Lácteos",
        3.0,
        LocalDate.of(2026, 10, 15),
        "Comedor",
        4L,
        5L,
        "Calle 1",
        -34.6,
        -58.3);
  }
}
