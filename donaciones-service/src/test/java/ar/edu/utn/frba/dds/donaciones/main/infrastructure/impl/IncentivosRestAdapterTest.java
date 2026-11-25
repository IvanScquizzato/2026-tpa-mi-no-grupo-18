package ar.edu.utn.frba.dds.donaciones.main.infrastructure.impl;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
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

class IncentivosRestAdapterTest {

  private RestApiCallerService restApiCallerService;
  private IncentivosRestAdapter adapter;

  @BeforeEach
  void setUp() {
    restApiCallerService = Mockito.mock(RestApiCallerService.class);
    adapter = new IncentivosRestAdapter(restApiCallerService, "http://test", 3, 0);
  }

  @Test
  @DisplayName("Reintenta tres veces ante 5xx y propaga la excepción")
  void test5xxReintenta() {
    doThrow(new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR))
        .when(restApiCallerService).post(anyString(), any(), eq(Void.class));

    assertThrows(HttpServerErrorException.class, () -> adapter.agregarDonacion(
        1L, 2L, 3.0, "Sub", "Cat", LocalDate.of(2026, 10, 15), null));

    verify(restApiCallerService, times(3)).post(anyString(), any(), eq(Void.class));
  }

  @Test
  @DisplayName("No reintenta ante 4xx")
  void test4xxNoReintenta() {
    doThrow(new HttpClientErrorException(HttpStatus.BAD_REQUEST))
        .when(restApiCallerService).post(anyString(), any(), eq(Void.class));

    assertThrows(HttpClientErrorException.class, () -> adapter.agregarDonacion(
        1L, 2L, 3.0, "Sub", "Cat", LocalDate.of(2026, 10, 15), null));

    verify(restApiCallerService, times(1)).post(anyString(), any(), eq(Void.class));
  }

  @Test
  @DisplayName("Reintenta tres veces ante connection refused y propaga la excepción")
  void testConnectionRefusedReintenta() {
    doThrow(new ResourceAccessException("Connection refused"))
        .when(restApiCallerService).post(anyString(), any(), eq(Void.class));

    assertThrows(ResourceAccessException.class, () -> adapter.agregarDonacion(
        1L, 2L, 3.0, "Sub", "Cat", LocalDate.of(2026, 10, 15), null));

    verify(restApiCallerService, times(3)).post(anyString(), any(), eq(Void.class));
  }

  @Test
  @DisplayName("actualizarDonacion también reintenta tres veces ante 5xx")
  void testActualizar5xx() {
    doThrow(new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR))
        .when(restApiCallerService).put(anyString(), isNull());

    assertThrows(HttpServerErrorException.class,
        () -> adapter.actualizarDonacion(1L, "Comedor"));

    verify(restApiCallerService, times(3)).put(anyString(), isNull());
  }
}
