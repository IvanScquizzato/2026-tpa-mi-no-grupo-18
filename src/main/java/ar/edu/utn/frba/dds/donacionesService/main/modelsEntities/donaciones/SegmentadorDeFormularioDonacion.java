package ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donaciones;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.estadoDonaciones.EstadoDeUnaDonacion;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.estadoDonaciones.TipoDeEstado;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SegmentadorDeFormularioDonacion {

  public List<Donacion> segmentar(List<Bien> bienesADonar){
    // Agrupo los bienes por subcategoría y fecha de vencimiento.
    Map<String, List<Bien>> bienesAgrupados = bienesADonar.stream()
        .collect(Collectors.groupingBy(bien -> {
            String subcat = (bien.getSubcategoria() != null) ? bien.getSubcategoria().getNombre() : "SIN_SUBCATEGORIA";
            String vencimiento = (bien.getFechaVencimiento() != null) ? bien.getFechaVencimiento().toString() : "SIN_VENCIMIENTO";
            return subcat + "_" + vencimiento;
        }));

    // Mapeo los grupos de bienes en donaciones independientes
    return bienesAgrupados.values().stream()
        .map(bienes -> {
          Donacion donacion = new Donacion();
          donacion.setFechaDeCreacion(LocalDate.now());
          
          // La subcategoría de la donación es la del primer bien del grupo
          if (bienes.get(0).getSubcategoria() != null) {
              donacion.setSubcategoria(bienes.get(0).getSubcategoria().getNombre());
          }
          
          bienes.forEach(donacion::agregarBien);

          donacion.agregarEstado(new EstadoDeUnaDonacion(
              TipoDeEstado.DEPOSITO,
              LocalDate.now(),
              "Segmentación automática por subcategoría"
          ));
          return donacion;
        }).collect(Collectors.toList());
  }

}
