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
    //agrupo de bienes. Puede quedar solo subcategoria si no tiene fecha de vencimiento, sino es el la combinacion de ambas
    Map<String,List<Bien>> bienesAgrupados = bienesADonar.stream()
        .collect(Collectors.groupingBy(bien-> bien.getSubcategoria().getNombre() + (bien.getFechaVencimiento() != null ? bien.getFechaVencimiento().toString() : "")));

    //Mapeo los bienes en donaciones
    return bienesAgrupados.values().stream()
        .map(bienes->{
          Donacion donacion = new Donacion();
          donacion.setFechaDeCreacion(LocalDate.now());
          donacion.setSubcategoria(bienes.get(0).getSubcategoria().getNombre());
          bienes.forEach(bien -> donacion.agregarBien(bien));

          donacion.agregarEstado(new EstadoDeUnaDonacion(
              TipoDeEstado.DEPOSITO,
              LocalDate.now(),
              ""
          ));
          return donacion;
        }).collect(Collectors.toList());

  }

}
