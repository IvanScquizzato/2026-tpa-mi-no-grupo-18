package ar.edu.utn.frba.dds.incentivos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.dds.incentivos.main.dtos.RespuestaPublicacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.paqueteN8N.PaqueteN8N;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.paquete.paqueteN8N.PaqueteN8NAdapter;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

class PaqueteN8NAdapterTest {

  private static final String URL = "http://n8n:5678/webhook/insignias";

  @Test
  void enviaYGuardaLaEvidencia() {
    RestTemplate restTemplate = mock(RestTemplate.class);
    when(restTemplate.postForObject(
        eq(URL), any(HttpEntity.class), eq(RespuestaPublicacion.class)))
        .thenReturn(new RespuestaPublicacion("ENVIADA", "https://t.me/c/1/2"));

    PaqueteN8N paquete = new PaqueteN8N(
        Map.of("nombreInsignia", "Donador Novato"), "clave-1");
    new PaqueteN8NAdapter(restTemplate, URL).enviar(paquete);

    assertEquals(PaqueteN8N.EstadoMensaje.ENVIADO, paquete.getEstado());
    assertEquals("https://t.me/c/1/2", paquete.getEvidenciaUrl());
    assertEquals("clave-1", paquete.getClaveIdempotencia());
  }

  @Test
  void sinWebhookNoUsaDummyYNoSeReintenta() {
    PaqueteN8N paquete = new PaqueteN8N(
        Map.of("nombreInsignia", "Donador Novato"), "clave-2");

    assertThrows(IllegalStateException.class,
        () -> new PaqueteN8NAdapter(mock(RestTemplate.class), "").enviar(paquete));

    assertEquals(PaqueteN8N.EstadoMensaje.ERROR, paquete.getEstado());
    assertTrue(paquete.getCantidadDeIntentos() > 0);
    assertFalse(paquete.puedeReintentarse());
    assertNotNull(paquete.getUltimoError());
  }

  @Test
  void errorTransitorioQuedaEnErrorYSePuedeReintentar() {
    RestTemplate restTemplate = mock(RestTemplate.class);
    when(restTemplate.postForObject(
        eq(URL), any(HttpEntity.class), eq(RespuestaPublicacion.class)))
        .thenThrow(new RestClientException("n8n caido"));

    PaqueteN8N paquete = new PaqueteN8N(
        Map.of("nombreInsignia", "Donador Novato"), "clave-3");

    assertThrows(RuntimeException.class,
        () -> new PaqueteN8NAdapter(restTemplate, URL).enviar(paquete));

    assertEquals(PaqueteN8N.EstadoMensaje.ERROR, paquete.getEstado());
    assertEquals(1, paquete.getCantidadDeIntentos());
    assertTrue(paquete.puedeReintentarse());
    assertNotNull(paquete.getUltimoError());
  }
}
