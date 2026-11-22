package ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.mapper;

import ar.edu.utn.frba.dds.front_end_app.dto.CoberturaVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.NecesidadVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.CoberturaDTO;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.NecesidadDTO;
import java.util.List;

/**
 * Unico lugar donde {@code NecesidadDTO} (contrato con donaciones-service) se
 * convierte en lo que muestran misNecesidades y detalleNecesidad.
 * Clase pura (sin Spring) para poder testearla sin levantar contexto.
 *
 * Fallbacks: subcategoria "General" sin unidad, cantidades {@code null} en 0,
 * historial vacio. Cobertura {@code null} si falta alguno de sus datos.
 */
public final class NecesidadVistaMapper {

  static final String SUBCATEGORIA_DEFAULT = "General";

  private NecesidadVistaMapper() {
  }

  public static List<NecesidadVistaDto> aVista(List<NecesidadDTO> necesidades) {
    if (necesidades == null) {
      return List.of();
    }
    return necesidades.stream().map(NecesidadVistaMapper::aVista).toList();
  }

  public static NecesidadVistaDto aVista(NecesidadDTO necesidad) {
    boolean tieneSubcategoria = necesidad.subcategoria() != null;
    return new NecesidadVistaDto(
        necesidad.id(),
        necesidad.tipoNecesidad(),
        tieneSubcategoria ? necesidad.subcategoria().nombre() : SUBCATEGORIA_DEFAULT,
        tieneSubcategoria && necesidad.subcategoria().unidadDeMedida() != null
            ? necesidad.subcategoria().unidadDeMedida() : "",
        valorOCero(necesidad.cantidad()),
        valorOCero(necesidad.cantidadDonada()),
        necesidad.periodoRecurrencia(),
        necesidad.proximoReinicio(),
        necesidad.tiempoParaProximoReinicio(),
        necesidad.historialDePeriodos() != null ? necesidad.historialDePeriodos() : List.of(),
        aVista(necesidad.cobertura()));
  }

  static CoberturaVistaDto aVista(CoberturaDTO cobertura) {
    if (cobertura == null
        || cobertura.porcentaje() == null
        || cobertura.satisfecha() == null
        || cobertura.restante() == null) {
      return null;
    }
    return new CoberturaVistaDto(
        porcentajeVisible(cobertura.porcentaje()),
        cobertura.satisfecha(),
        cobertura.restante());
  }

  /**
   * Trunca a entero para no mostrar 100% en una necesidad no satisfecha;
   * si hay algo donado (menos de 1%) muestra 1% para no aparentar 0.
   */
  static int porcentajeVisible(double porcentaje) {
    if (porcentaje <= 0) {
      return 0;
    }
    if (porcentaje < 1) {
      return 1;
    }
    return (int) Math.floor(porcentaje);
  }

  private static double valorOCero(Double valor) {
    return valor == null ? 0.0 : valor;
  }
}
