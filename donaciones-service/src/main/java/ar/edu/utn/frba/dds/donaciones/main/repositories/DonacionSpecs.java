package ar.edu.utn.frba.dds.donaciones.main.repositories;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.EstadoDeUnaDonacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.TipoDeEstado;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications componibles para filtrar donaciones. Un parametro nulo o
 * vacio devuelve una especificacion que no restringe nada.
 */
public final class DonacionSpecs {

  private DonacionSpecs() {
  }

  private static Specification<Donacion> sinRestriccion() {
    return (root, query, cb) -> cb.conjunction();
  }

  public static Specification<Donacion> porDonante(Long idDonante) {
    if (idDonante == null) {
      return sinRestriccion();
    }
    return (root, query, cb) -> cb.equal(root.get("idDonante"), idDonante);
  }

  public static Specification<Donacion> porNecesidad(Long idNecesidad) {
    if (idNecesidad == null) {
      return sinRestriccion();
    }
    return (root, query, cb) -> cb.equal(root.get("necesidad").get("id"), idNecesidad);
  }

  public static Specification<Donacion> porSubcategorias(List<Long> subcategoriaIds) {
    if (subcategoriaIds == null || subcategoriaIds.isEmpty()) {
      return sinRestriccion();
    }
    return (root, query, cb) -> root.get("subcategoria").get("id").in(subcategoriaIds);
  }

  public static Specification<Donacion> porCategorias(List<Long> categoriaIds) {
    if (categoriaIds == null || categoriaIds.isEmpty()) {
      return sinRestriccion();
    }
    return (root, query, cb) ->
        root.get("subcategoria").get("categoria").get("id").in(categoriaIds);
  }

  public static Specification<Donacion> porRangoDeFecha(LocalDate desde, LocalDate hasta) {
    return (root, query, cb) -> {
      Predicate predicado = cb.conjunction();
      if (desde != null) {
        predicado = cb.and(predicado,
            cb.greaterThanOrEqualTo(root.<LocalDate>get("fechaDeCreacion"), desde));
      }
      if (hasta != null) {
        predicado = cb.and(predicado,
            cb.lessThanOrEqualTo(root.<LocalDate>get("fechaDeCreacion"), hasta));
      }
      return predicado;
    };
  }

  /**
   * Estado actual = el ultimo estado registrado de la donacion (el de mayor id),
   * igual que Donacion#getEstadosDeDonaciones().getLast().
   */
  public static Specification<Donacion> porEstadoActual(TipoDeEstado estado) {
    if (estado == null) {
      return sinRestriccion();
    }
    return (root, query, cb) -> {
      Subquery<Long> ultimoEstadoId = query.subquery(Long.class);
      Root<Donacion> sub = ultimoEstadoId.from(Donacion.class);
      Join<Donacion, EstadoDeUnaDonacion> estadosSub = sub.join("estadosDeDonaciones");
      ultimoEstadoId.select(cb.max(estadosSub.<Long>get("id"))).where(cb.equal(sub, root));

      Join<Donacion, EstadoDeUnaDonacion> estados = root.join("estadosDeDonaciones");
      return cb.and(
          cb.equal(estados.get("id"), ultimoEstadoId),
          cb.equal(estados.get("tipo"), estado));
    };
  }
}
