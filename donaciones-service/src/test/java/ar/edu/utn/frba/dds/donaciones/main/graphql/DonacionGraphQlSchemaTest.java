package ar.edu.utn.frba.dds.donaciones.main.graphql;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.dds.donaciones.main.dtos.categoria.SubcategoriaResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.BienResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.DonacionFiltro;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.TipoDeEstado;
import ar.edu.utn.frba.dds.donaciones.main.services.DonacionService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.graphql.ExecutionGraphQlService;
import org.springframework.graphql.execution.DefaultExecutionGraphQlService;
import org.springframework.graphql.execution.GraphQlSource;
import org.springframework.graphql.data.method.annotation.support.AnnotatedControllerConfigurer;
import org.springframework.graphql.test.tester.ExecutionGraphQlServiceTester;

/**
 * Valida que el schema .graphqls y el controller encajan (nombres, tipos y
 * binding del filtro), sin levantar el contexto completo de Spring Boot.
 */
class DonacionGraphQlSchemaTest {

  private DonacionService servicio;
  private ExecutionGraphQlServiceTester tester;

  @BeforeEach
  void setUp() {
    servicio = Mockito.mock(DonacionService.class);

    GenericApplicationContext contexto = new GenericApplicationContext();
    contexto.registerBean(DonacionGraphQlController.class, () -> new DonacionGraphQlController(servicio));
    contexto.refresh();

    AnnotatedControllerConfigurer configurer = new AnnotatedControllerConfigurer();
    configurer.setApplicationContext(contexto);
    configurer.afterPropertiesSet();

    GraphQlSource source = GraphQlSource.schemaResourceBuilder()
        .schemaResources(new ClassPathResource("graphql/donaciones.graphqls"))
        .configureRuntimeWiring(configurer)
        .build();
    ExecutionGraphQlService service = new DefaultExecutionGraphQlService(source);
    tester = ExecutionGraphQlServiceTester.create(service);
  }

  @Test
  @DisplayName("La query recibe el filtro, lo bindea al record y devuelve solo los campos pedidos")
  void queryConFiltroYSeleccionDeCampos() {
    DonacionResponse respuesta = new DonacionResponse(9L,
        List.of(new BienResponse("Arroz", 3.0, "paquetes")), 3.0, "Arroz",
        TipoDeEstado.ENTREGADA, LocalDate.of(2026, 3, 10),
        new SubcategoriaResponse(4L, "ARROZ", 2L, "Alimentos", "kg"), 5L, null, null, "Comedor A");
    when(servicio.obtenerDonacionesFiltradas(argThat((DonacionFiltro f) -> f != null
        && Long.valueOf(1L).equals(f.idDonante())
        && f.estado() == TipoDeEstado.ENTREGADA
        && List.of(2L).equals(f.categoriaIds())
        && "2026-01-01".equals(f.fechaDesde()))))
        .thenReturn(List.of(respuesta));

    tester.document("""
            {
              donaciones(filtro: {idDonante: 1, estado: ENTREGADA, categoriaIds: [2], fechaDesde: "2026-01-01"}) {
                id
                estado
                ultimaActualizacion
                subcategoria { nombre categoriaNombre }
                bienes { nombre cantidad }
              }
            }
            """)
        .execute()
        .path("donaciones[0].id").entity(String.class).isEqualTo("9")
        .path("donaciones[0].estado").entity(String.class).isEqualTo("ENTREGADA")
        .path("donaciones[0].ultimaActualizacion").entity(String.class).isEqualTo("2026-03-10")
        .path("donaciones[0].subcategoria.categoriaNombre").entity(String.class).isEqualTo("Alimentos")
        .path("donaciones[0].bienes[0].cantidad").entity(Double.class).isEqualTo(3.0)
        .path("donaciones[0].nombreEntidad").pathDoesNotExist();
  }

  @Test
  @DisplayName("El filtro es opcional")
  void querySinFiltro() {
    when(servicio.obtenerDonacionesFiltradas(null)).thenReturn(List.of());

    tester.document("{ donaciones { id } }")
        .execute()
        .path("donaciones").entityList(Object.class).hasSize(0);
  }
}
