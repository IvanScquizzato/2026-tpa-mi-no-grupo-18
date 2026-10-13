package ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.mapper;

import ar.edu.utn.frba.dds.front_end_app.dto.DireccionDto;
import ar.edu.utn.frba.dds.front_end_app.dto.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.EntidadVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.MetricaVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.NecesidadResumenDto;
import ar.edu.utn.frba.dds.front_end_app.dto.NecesidadResponse;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Unico lugar donde se derivan metricas, progreso, criticidad y fallbacks de
 * {@code EntidadBeneficiariaResponse}. Clase pura (sin Spring) para poder
 * testearla sin levantar contexto.
 *
 * Fallbacks: ubicacion {@code null} cuando el backend no trae direccion
 * (el template omite la linea), descripcion "Descripcion pendiente",
 * imagen {@code null}, impacto 0 con icono por tipo.
 */
public final class EntidadVistaMapper {

  private static final double UMBRAL_CRITICO = 30.0;
  private static final String DESCRIPCION_PENDIENTE = "Descripcion pendiente";
  private static final String ICONO_DEFAULT = "fa-hand-holding-heart";

  private static final Map<String, String> ICONOS_POR_TIPO = Map.of(
      "COMEDOR", "fa-users",
      "EDUCACION", "fa-graduation-cap",
      "SALUD", "fa-heart-pulse",
      "ONG", "fa-hand-holding-heart",
      "REFUGIO", "fa-bed");

  private EntidadVistaMapper() {
  }

  public static List<EntidadVistaDto> aVista(List<EntidadBeneficiariaResponse> responses) {
    return responses.stream().map(EntidadVistaMapper::aVista).collect(Collectors.toList());
  }

  public static EntidadVistaDto aVista(EntidadBeneficiariaResponse response) {
    List<NecesidadResponse> necesidades = response.necesidades() != null ? response.necesidades() : List.of();

    List<MetricaVistaDto> metricas = necesidades.stream()
        .map(EntidadVistaMapper::aMetrica)
        .collect(Collectors.toList());

    boolean algunaCritica = metricas.stream().anyMatch(MetricaVistaDto::critica);

    List<NecesidadResumenDto> resumen = metricas.stream()
        .sorted(Comparator.comparing(MetricaVistaDto::critica).reversed())
        .map(m -> new NecesidadResumenDto(
            m.nombre(), m.cantidadRequerida(), m.cantidadDonada(), m.porcentaje(),
            m.critica(), m.critica() ? "alerta" : ""))
        .collect(Collectors.toList());

    return new EntidadVistaDto(
        response.id(),
        response.razonSocial(),
        response.tipo(),
        formatearUbicacion(response.direccion()),
        DESCRIPCION_PENDIENTE,
        null,
        metricas,
        progresoPonderado(necesidades),
        algunaCritica ? "alerta" : "",
        0,
        iconoPara(response.tipo()),
        resumen);
  }

  private static MetricaVistaDto aMetrica(NecesidadResponse necesidad) {
    int requerida = aInt(necesidad.cantidad());
    int donada = aInt(necesidad.cantidadDonada());
    return new MetricaVistaDto(
        necesidad.subcategoria() != null ? necesidad.subcategoria() : "Sin nombre",
        requerida,
        donada,
        porcentaje(donada, requerida),
        esCritica(donada, requerida, necesidad.tipoNecesidad()));
  }

  private static int porcentaje(int donada, int requerida) {
    if (requerida <= 0) {
      return 0;
    }
    return (int) Math.round(donada * 100.0 / requerida);
  }

  private static boolean esCritica(int donada, int requerida, String tipoNecesidad) {
    if ("EXTRAORDINARIA".equalsIgnoreCase(tipoNecesidad)) {
      return true;
    }
    return requerida > 0 && donada * 100.0 / requerida < UMBRAL_CRITICO;
  }

  private static int progresoPonderado(List<NecesidadResponse> necesidades) {
    int totalRequerida = necesidades.stream().mapToInt(n -> aInt(n.cantidad())).sum();
    if (totalRequerida <= 0) {
      return 0;
    }
    int totalDonada = necesidades.stream().mapToInt(n -> aInt(n.cantidadDonada())).sum();
    return (int) Math.round(totalDonada * 100.0 / totalRequerida);
  }

  private static String iconoPara(String tipo) {
    if (tipo == null) {
      return ICONO_DEFAULT;
    }
    return ICONOS_POR_TIPO.getOrDefault(tipo.toUpperCase(), ICONO_DEFAULT);
  }

  private static int aInt(Double valor) {
    return valor == null ? 0 : (int) Math.round(valor);
  }

  static String formatearUbicacion(DireccionDto direccion) {
    if (direccion == null) {
      return null;
    }
    StringBuilder sb = new StringBuilder();
    if (direccion.calle() != null && !direccion.calle().isBlank()) {
      sb.append(direccion.calle().trim());
    }
    if (direccion.altura() != null) {
      if (!sb.isEmpty()) {
        sb.append(' ');
      }
      sb.append(direccion.altura());
    }
    if (direccion.ciudad() != null && !direccion.ciudad().isBlank()) {
      if (!sb.isEmpty()) {
        sb.append(", ");
      }
      sb.append(direccion.ciudad().trim());
    }
    return sb.isEmpty() ? null : sb.toString();
  }
}
