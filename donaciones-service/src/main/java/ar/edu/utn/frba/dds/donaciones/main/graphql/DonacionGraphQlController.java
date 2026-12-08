package ar.edu.utn.frba.dds.donaciones.main.graphql;

import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.DonacionFiltro;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dds.donaciones.main.services.DonacionService;
import java.util.List;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;

/**
 * Interfaz GraphQL de solo lectura para consultar donaciones con filtros
 * dinamicos. Misma autorizacion que el REST: un administrador con
 * VER_TODAS_LAS_DONACIONES ve todo; un donante debe indicar su propio idDonante.
 */
@Controller
public class DonacionGraphQlController {
  private final DonacionService donacionService;

  public DonacionGraphQlController(DonacionService donacionService) {
    this.donacionService = donacionService;
  }

  @QueryMapping
  @PreAuthorize("hasAnyRole('ADMINISTRADOR') and hasAnyAuthority('VER_TODAS_LAS_DONACIONES') "
      + "or (#filtro != null and #filtro.idDonante() != null "
      + "and @validadorDeAutorizacion.puedeVerDonacionesDeDonante(#filtro.idDonante(), authentication))")
  public List<DonacionResponse> donaciones(@Argument DonacionFiltro filtro) {
    return donacionService.obtenerDonacionesFiltradas(filtro);
  }
}
