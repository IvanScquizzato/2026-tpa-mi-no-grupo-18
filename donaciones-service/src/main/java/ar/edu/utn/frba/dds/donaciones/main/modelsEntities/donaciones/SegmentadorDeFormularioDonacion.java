package ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.EstadoDeUnaDonacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.TipoDeEstado;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SegmentadorDeFormularioDonacion {
  private static final Logger log = LoggerFactory.getLogger(SegmentadorDeFormularioDonacion.class);

  public List<Donacion> segmentar(List<Bien> bienesADonar){
    if (bienesADonar == null || bienesADonar.isEmpty()) {
      log.warn("[Flujo 3] Segmentador recibió una lista de bienes nula o vacía.");
      return List.of();
    }
    log.debug("[Flujo 3] Iniciando segmentación automática de {} bienes por criterio (subcategoría, estado, fechaVencimiento).",
        bienesADonar.size());
    // Agrupo los bienes por subcategoría, estado (nuevo/usado) y fecha de vencimiento.
    Map<String, List<Bien>> bienesAgrupados = bienesADonar.stream()
        .collect(Collectors.groupingBy(bien -> {
            String subcat = (bien.getSubcategoria() != null) ? bien.getSubcategoria().getNombre() : "SIN_SUBCATEGORIA";
            String estado = (bien.getEstado() != null) ? bien.getEstado().name() : "SIN_ESTADO";
            String vencimiento = (bien.getFechaVencimiento() != null) ? bien.getFechaVencimiento().toString() : "SIN_VENCIMIENTO";
            return subcat + "_" + estado + "_" + vencimiento;
        }));

    // Mapeo los grupos de bienes en donaciones independientes
    List<Donacion> resultado = bienesAgrupados.entrySet().stream()
        .map(entry -> {
          String claveSegmento = entry.getKey();
          List<Bien> bienes = entry.getValue();
          Donacion donacion = new Donacion();
          donacion.setFechaDeCreacion(AppClock.now().toLocalDate());
          
          // La subcategoría de la donación es la del primer bien del grupo
          if (bienes.getFirst().getSubcategoria() != null) {
              donacion.setSubcategoria(bienes.getFirst().getSubcategoria());
          } else {
              log.warn("[Flujo 3] Segmento '{}' contiene bienes sin subcategoría asignada.", claveSegmento);
          }
          
          bienes.forEach(donacion::agregarBien);

          donacion.agregarEstado(new EstadoDeUnaDonacion(
              TipoDeEstado.DEPOSITO,
              AppClock.now().toLocalDate(),
              "Segmentación automática por subcategoría, estado y vencimiento",
              "SEGMENTADOR DE DONACIONES"
          ));
          log.debug("[Flujo 3] Segmento '{}' -> donación independiente creada con {} bienes (cantidadTotal={}) en estado DEPOSITO.",
              claveSegmento, bienes.size(), donacion.getCantidad());
          return donacion;
        }).collect(Collectors.toList());

    log.info("[Flujo 3] Segmentación finalizada: {} bienes agrupados en {} donaciones independientes (claves={}).",
        bienesADonar.size(), resultado.size(), bienesAgrupados.keySet());
    return resultado;
  }

}
