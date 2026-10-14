package ar.edu.utn.frba.dds.front_end_app.controllers;

import ar.edu.utn.frba.dds.front_end_app.dto.CategoriaNecesidadDto;
import ar.edu.utn.frba.dds.front_end_app.dto.CifraImpactoDto;
import ar.edu.utn.frba.dds.front_end_app.dto.DonacionVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.EntidadesAyudadasResponse;
import ar.edu.utn.frba.dds.front_end_app.dto.EntidadDetalleDto;
import ar.edu.utn.frba.dds.front_end_app.dto.EntidadVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.IncentivosVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.InsumoNecesidadDto;
import ar.edu.utn.frba.dds.front_end_app.dto.PinMapaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.PuntoCercanoDto;
import ar.edu.utn.frba.dds.front_end_app.exceptions.BackendNoDisponibleException;
import ar.edu.utn.frba.dds.front_end_app.services.IdentidadService;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.DonacionApiService;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.EntidadBeneficiariaApiService;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.mapper.DonacionMapper;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.incentivos.IncentivosApiService;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.incentivos.mapper.IncentivosMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequestMapping("/personaDonante")
@Controller
public class PersonaDonanteController {

  private final IdentidadService identidadService;
  private final DonacionApiService donacionApiService;
  private final IncentivosApiService incentivosApiService;
  private final EntidadBeneficiariaApiService entidadBeneficiariaApiService;

  public PersonaDonanteController(
      IdentidadService identidadService,
      DonacionApiService donacionApiService,
      IncentivosApiService incentivosApiService,
      EntidadBeneficiariaApiService entidadBeneficiariaApiService) {
    this.identidadService = identidadService;
    this.donacionApiService = donacionApiService;
    this.incentivosApiService = incentivosApiService;
    this.entidadBeneficiariaApiService = entidadBeneficiariaApiService;
  }

  @ModelAttribute("esInvitado")
  public boolean esInvitado(HttpSession session) {
    return identidadService.esInvitado(session);
  }

  @GetMapping("/")
  public String home(Model model) {
    return "redirect:/personaDonante/misDonaciones";
  }

  @GetMapping("/misDonaciones")
  public String misDonaciones(Model model, HttpSession session) {
    Long donanteId = identidadService.donanteIdActual(session);
    if (donanteId == null) {
      return "redirect:/login";
    }

    model.addAttribute("titulo", "Mis donaciones");
    model.addAttribute("vistaActual", "misDonaciones");

    List<DonacionVistaDto> donaciones;
    boolean errorCarga = false;
    try {
      donaciones = donacionApiService.obtenerPorDonante(donanteId);
    } catch (BackendNoDisponibleException e) {
      donaciones = List.of();
      errorCarga = true;
    }

    model.addAttribute("donaciones", donaciones);
    model.addAttribute("errorCarga", errorCarga);
    model.addAttribute("estados", DonacionMapper.ESTADOS_DISPONIBLES);
    model.addAttribute("categorias", valoresDistintos(donaciones, DonacionVistaDto::categoria));
    model.addAttribute("subcategorias", valoresDistintos(donaciones, DonacionVistaDto::subcategoria));
    return "personaDonante/misDonaciones";
  }

  private static List<String> valoresDistintos(List<DonacionVistaDto> donaciones, Function<DonacionVistaDto, String> extractor) {
    return donaciones.stream()
        .map(extractor)
        .filter(Objects::nonNull)
        .distinct()
        .collect(Collectors.toList());
  }
  @GetMapping("/entidadesBeneficiarias")
  public String entidadesBeneficiarias(
      Model model,
      HttpSession session,
      @RequestParam(required = false) String busqueda,
      @RequestParam(required = false) String tipo) {
    model.addAttribute("titulo", "Entidades beneficiarias");
    model.addAttribute("vistaActual", "entidadesBeneficiarias");

    model.addAttribute("tiposEntidad", List.of("Todas", "Educación", "Comedores", "Salud", "Refugios"));
    String tipoActivo = (tipo == null || tipo.isBlank()) ? "Todas" : tipo;
    model.addAttribute("tipoEntidadActivo", tipoActivo);
    model.addAttribute("busquedaActiva", busqueda != null ? busqueda : "");

    List<EntidadVistaDto> entidades;
    boolean errorCargaEntidades = false;
    try {
      entidades = entidadBeneficiariaApiService.obtenerConFiltros(vacioANull(busqueda), vacioANull(tipo));
    } catch (BackendNoDisponibleException e) {
      entidades = List.of();
      errorCargaEntidades = true;
    }

    model.addAttribute("entidades", entidades);
    model.addAttribute("errorCarga", errorCargaEntidades);

    Long donanteId = identidadService.donanteIdActual(session);
    boolean mostrarConteo = donanteId != null;
    Long cantidadEntidadesAyudadas = null;
    boolean errorConteo = false;
    if (mostrarConteo) {
      try {
        EntidadesAyudadasResponse conteo = donacionApiService.contarEntidadesAyudadas(donanteId);
        cantidadEntidadesAyudadas = conteo.cantidad();
      } catch (BackendNoDisponibleException e) {
        errorConteo = true;
      }
    }

    model.addAttribute("mostrarConteo", mostrarConteo && !errorConteo);
    model.addAttribute("cantidadEntidadesAyudadas", cantidadEntidadesAyudadas);
    model.addAttribute("errorConteo", errorConteo);

    return "personaDonante/entidadesBeneficiarias";
  }

  private static String vacioANull(String valor) {
    return (valor == null || valor.isBlank()) ? null : valor;
  }
  @GetMapping("/incentivos")
  public String incentivos(Model model, HttpSession session) {
    Long donanteId = identidadService.donanteIdActual(session);
    if (donanteId == null) {
      return "redirect:/login";
    }

    model.addAttribute("titulo", "Incentivos");
    model.addAttribute("vistaActual", "incentivos");

    IncentivosVistaDto incentivos;
    boolean errorCarga = false;
    try {
      incentivos = incentivosApiService.obtenerIncentivos(donanteId);
    } catch (BackendNoDisponibleException e) {
      incentivos = IncentivosMapper.soloFallback();
      errorCarga = true;
    }

    model.addAttribute("errorCarga", errorCarga);
    model.addAttribute("categorias", incentivos.categorias());
    model.addAttribute("categoriaActual", incentivos.categoriaActual());
    model.addAttribute("categoriaSiguiente", incentivos.categoriaSiguiente());
    model.addAttribute("misionesFaltantesCategoria", incentivos.misionesFaltantesCategoria());
    model.addAttribute("filtrosCategoriaMision", incentivos.filtrosCategoriaMision());
    model.addAttribute("misiones", incentivos.misiones());
    model.addAttribute("insignias", incentivos.insignias());
    model.addAttribute("insigniasObtenidas", incentivos.insigniasObtenidas());
    model.addAttribute("insigniasTotales", incentivos.insigniasTotales());

    return "personaDonante/incentivos";
  }
  @GetMapping("/mapaDonaciones")
  public String mapaDonaciones(Model model) {
    model.addAttribute("titulo", "Mapa donaciones");
    model.addAttribute("vistaActual", "mapaDonaciones");

    model.addAttribute("donacionEnRuta", new DonacionVistaDto(
        1L, "3 camperas de abrigo", "Ropa", "Abrigos",
        "Donación de la campaña de invierno.", "En transporte", "activo", null, true));

    model.addAttribute("pines", List.of(
        new PinMapaDto(1L, "Escuela Primaria 12", "pinTrasladoActivo",
            "En ruta", "25 min", "/personaDonante/entidadesBeneficiarias", true),
        new PinMapaDto(2L, "Escuela Secundaria 8", "pinDestinoEscuela",
            "Destino", null, "/personaDonante/entidadesBeneficiarias", false),
        new PinMapaDto(3L, "Comedor Los Bajitos", "pinEntregadoComedor",
            "Entregado", null, "/personaDonante/entidadesBeneficiarias", false)));

    model.addAttribute("puntosCercanos", List.of(
        new PuntoCercanoDto(1L, "Punto Community Centro", "Av. Corrientes 1200",
            "Lun a Sáb de 9 a 18 hs", true, "En ruta", "25 min"),
        new PuntoCercanoDto(2L, "Biblioteca San Martín", "Av. Santa Fe 890",
            "Lun a Vie de 10 a 19 hs", false, "Disponible", null),
        new PuntoCercanoDto(3L, "Centro Cultural Recoleta", "Av. Independencia 1234",
            "Mar a Dom de 10 a 22 hs", false, "Disponible", null),
        new PuntoCercanoDto(4L, "Casa de la Solidaridad", "Rivadavia 456",
            "Sáb de 11 a 16 hs", false, "Disponible", null)));

    model.addAttribute("tiposPunto", List.of("Todos", "Puntos de acopio", "Comedores", "Escuelas"));
    model.addAttribute("tipoPuntoActivo", "Todos");
    return "personaDonante/mapaDonaciones";
  }

  @GetMapping("/verNecesidadEntidad/{id}")
  public String verNecesidadEntidad(@PathVariable Long id, Model model) {
    model.addAttribute("titulo", "Necesidades de la entidad");
    model.addAttribute("vistaActual", "verNecesidadEntidad");
    model.addAttribute("entidadId", id);

    model.addAttribute("entidad", new EntidadDetalleDto(
        id,
        "Comedor Los Bajitos",
        "COMEDOR",
        "Av. Siempreviva 742, Villa-emergente",
        "Comedor de barrio que sirve comidas a 120 familias por semana.",
        "/img/mapa.jpg",
        true,
        List.of(
            new CifraImpactoDto("fa-users", "120", "familias por semana"),
            new CifraImpactoDto("fa-box-open", "2.400", "platos servidos"),
            new CifraImpactoDto("fa-calendar-check", "36", "meses funcionando"))));

    model.addAttribute("categorias", List.of(
        new CategoriaNecesidadDto(
            "Alimentos no perecederos",
            "Productos de almacén que se conservan sin frío y hay que reponer todo el año.",
            "fa-basket-shopping", "teal", "Mensual",
            List.of(
                new InsumoNecesidadDto("Arroz", 200, 150, 75, false, false, "teal"),
                new InsumoNecesidadDto("Aceite", 60, 12, 20, true, false, "red"),
                new InsumoNecesidadDto("Latas de tomate", 300, 240, 80, false, false, "teal"),
                new InsumoNecesidadDto("Fideos", 150, 150, 100, false, true, "green"))),

        new CategoriaNecesidadDto(
            "Frescos",
            "Frutas y verduras para las comidas de la semana.",
            "fa-leaf", "orange", null,
            List.of(
                new InsumoNecesidadDto("Papa", 100, 40, 40, false, false, "orange"),
                new InsumoNecesidadDto("Cebolla", 80, 64, 80, false, false, "teal"))),

        new CategoriaNecesidadDto(
            "Articulos para la fiesta de la primavera",
            "Solo se pide una vez al ano, para el evento del barrio.",
            "fa-cake-candles", "teal", "Anual",
            List.of(
                new InsumoNecesidadDto("Papel picote", 40, 4, 10, true, false, "red"),
                new InsumoNecesidadDto("Helado", 30, 30, 100, false, true, "green")))));

    return "personaDonante/verNecesidadEntidad";
  }
}
