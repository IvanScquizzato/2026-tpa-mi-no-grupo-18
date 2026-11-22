package ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.edu.utn.frba.dds.front_end_app.dto.CoberturaVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.NecesidadVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.SubcategoriaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.CoberturaDTO;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.NecesidadDTO;
import java.util.List;
import org.junit.jupiter.api.Test;

class NecesidadVistaMapperTest {

  private static NecesidadDTO necesidad(SubcategoriaResponse subcategoria, Double cantidad,
      Double cantidadDonada, CoberturaDTO cobertura) {
    return new NecesidadDTO(1L, subcategoria, "Extraordinaria", cantidad, cantidadDonada,
        null, null, null, null, null, null, null, null, null, null, null, null, null, null,
        cobertura);
  }

  private static final SubcategoriaResponse SILLAS =
      new SubcategoriaResponse(1L, "Sillas", 1L, "Muebles", "unidades");

  @Test
  void porcentajeSinDonacionesEsCero() {
    assertEquals(0, NecesidadVistaMapper.porcentajeVisible(0.0));
  }

  @Test
  void porcentajeExactoSeMantiene() {
    assertEquals(40, NecesidadVistaMapper.porcentajeVisible(40.0));
  }

  @Test
  void porcentajeSeTruncaYNoMuestra100SiNoEstaCompleta() {
    // 299 de 300
    assertEquals(99, NecesidadVistaMapper.porcentajeVisible(99.666));
  }

  @Test
  void donacionMenorAlUnoPorCientoSeMuestraComoUno() {
    // 1 de 300
    assertEquals(1, NecesidadVistaMapper.porcentajeVisible(0.333));
  }

  @Test
  void necesidadCubiertaMuestra100YSatisfecha() {
    NecesidadVistaDto vista = NecesidadVistaMapper.aVista(
        necesidad(SILLAS, 20.0, 20.0, new CoberturaDTO(100.0, true, 0.0)));

    assertEquals(100, vista.cobertura().porcentaje());
    assertTrue(vista.cobertura().satisfecha());
    assertEquals(0.0, vista.cobertura().restante());
  }

  @Test
  void necesidadParcialNoEstaSatisfechaYTieneRestante() {
    NecesidadVistaDto vista = NecesidadVistaMapper.aVista(
        necesidad(SILLAS, 30.0, 12.0, new CoberturaDTO(40.0, false, 18.0)));

    CoberturaVistaDto cobertura = vista.cobertura();
    assertEquals(40, cobertura.porcentaje());
    assertFalse(cobertura.satisfecha());
    assertEquals(18.0, cobertura.restante());
  }

  @Test
  void sinCoberturaLaVistaQuedaSinCobertura() {
    NecesidadVistaDto vista = NecesidadVistaMapper.aVista(necesidad(SILLAS, 30.0, 12.0, null));

    assertNull(vista.cobertura());
  }

  @Test
  void coberturaIncompletaSeTrataComoSinDatos() {
    NecesidadVistaDto vista = NecesidadVistaMapper.aVista(
        necesidad(SILLAS, 30.0, 12.0, new CoberturaDTO(40.0, null, 18.0)));

    assertNull(vista.cobertura());
  }

  @Test
  void sinSubcategoriaNiCantidadDonadaUsaFallbacks() {
    NecesidadVistaDto vista = NecesidadVistaMapper.aVista(necesidad(null, 30.0, null, null));

    assertEquals("General", vista.subcategoriaNombre());
    assertEquals("", vista.unidadDeMedida());
    assertEquals(0.0, vista.cantidadDonada());
    assertEquals(List.of(), vista.historialDePeriodos());
  }

  @Test
  void listaNulaDevuelveListaVacia() {
    assertEquals(List.of(), NecesidadVistaMapper.aVista((List<NecesidadDTO>) null));
  }
}
