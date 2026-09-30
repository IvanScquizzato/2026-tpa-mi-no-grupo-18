package ar.edu.utn.frba.dds.front_end_app.controllers;

import ar.edu.utn.frba.dds.front_end_app.dto.CategoriaDonanteDto;
import ar.edu.utn.frba.dds.front_end_app.dto.CategoriaNecesidadDto;
import ar.edu.utn.frba.dds.front_end_app.dto.CifraImpactoDto;
import ar.edu.utn.frba.dds.front_end_app.dto.DonacionVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.EntidadDetalleDto;
import ar.edu.utn.frba.dds.front_end_app.dto.EntidadVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.InsigniaVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.InsumoNecesidadDto;
import ar.edu.utn.frba.dds.front_end_app.dto.MetricaVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.MisionVistaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.NecesidadResumenDto;
import ar.edu.utn.frba.dds.front_end_app.dto.PinMapaDto;
import ar.edu.utn.frba.dds.front_end_app.dto.PuntoCercanoDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@RequestMapping("/personaDonante")
@Controller
public class PersonaDonanteController {
  @GetMapping("/")
  public String home(Model model) {
    return "redirect:/personaDonante/misDonaciones";
  }

  @GetMapping("/misDonaciones")
  public String misDonaciones(Model model) {
    model.addAttribute("titulo", "Mis donaciones");
    model.addAttribute("vistaActual", "misDonaciones");
    model.addAttribute("donaciones", List.of(
        new DonacionVistaDto(
            1L, "3 camperas de abrigo", "Ropa", "Abrigos",
            "Donacion de la campana de invierno.", "En transporte", "/img/mapa.jpg", true),

        new DonacionVistaDto(
            2L, "20 kilos de arroz", "Alimentos", "Granos",
            "Aporte al stock del comedor para el mes de mayo.", "Entregada",
            "/img/mapa.jpg", false),

        new DonacionVistaDto(
            3L, "4 frazadas", "Hogar", "Camas",
            "Frazadas para las salas del centro de salud.", "Entregada", null, false),

        new DonacionVistaDto(
            4L, "12 cuadernos y 8 lapiceras", "Educacion", "Material escolar",
            "Material escolar para el inicio de clases.", "Esperando asignacion", null, false)));

    model.addAttribute("estados", List.of(
        "Esperando asignacion", "En transporte", "Entregada"));
    model.addAttribute("categorias", List.of(
        "Ropa", "Alimentos", "Hogar", "Educacion"));
    model.addAttribute("subcategorias", List.of(
        "Abrigos", "Granos", "Camas", "Material escolar"));
    return "personaDonante/misDonaciones";
  }
  @GetMapping("/entidadesBeneficiarias")
  public String entidadesBeneficiarias(Model model) {
    model.addAttribute("titulo", "Entidades beneficiarias");
    model.addAttribute("vistaActual", "entidadesBeneficiarias");

    model.addAttribute("tiposEntidad", List.of("Todas", "Educación", "Comedores", "Salud", "Refugios"));
    model.addAttribute("tipoEntidadActivo", "Todas");

    model.addAttribute("entidades", List.of(
        new EntidadVistaDto(
            1L, "Comedor Los Bajitos", "COMEDOR",
            "Av. Siempreviva 742, Villa-emergente",
            "Comedor de barrio que sirve comidas a 120 familias por semana.",
            null,
            List.of(
                new MetricaVistaDto("Arroz", 200, 150, 75, false),
                new MetricaVistaDto("Aceite", 60, 12, 20, true),
                new MetricaVistaDto("Latas de tomate", 300, 240, 80, false)),
            60,
            "alerta",
            18,
            "fa-users",
            List.of(
                new NecesidadResumenDto("Aceite", 60, 12, 20, true, "alerta"),
                new NecesidadResumenDto("Arroz", 200, 150, 75, false, ""))),

        new EntidadVistaDto(
            2L, "Escuela Primaria 12", "EDUCACION",
            "Calle 45 Nº 1200, Palermo",
            "Escuela primaria con 320 alumnos que necesitan materiales de estudio.",
            "/img/mapa.jpg",
            List.of(
                new MetricaVistaDto("Cuadernos", 400, 400, 100, false),
                new MetricaVistaDto("Mochilas", 150, 45, 30, true)),
            65,
            "",
            11,
            "fa-graduation-cap",
            List.of(
                new NecesidadResumenDto("Mochilas", 150, 45, 30, true, "alerta"),
                new NecesidadResumenDto("Cuadernos", 400, 400, 100, false, ""))),

        new EntidadVistaDto(
            3L, "Puesto de Salud Sanatorial", "SALUD",
            "Av. Brasil 800, Caballito",
            "Centro de salud que atiende a personas en situación de calle.",
            null,
            List.of(new MetricaVistaDto("Frazadas", 90, 63, 70, false)),
            70,
            "",
            7,
            "fa-heart-pulse",
            List.of(new NecesidadResumenDto("Frazadas", 90, 63, 70, false, ""))),

        new EntidadVistaDto(
            4L, "Fundación Vida", "ONG",
            "Pueyrredón 1230, Almagro",
            "ONG que acompaña a familias en situación de emergencia habitacional.",
            null,
            List.of(new MetricaVistaDto("Camas nuevas", 50, 25, 50, false)),
            50,
            "alerta",
            4,
            "fa-hand-holding-heart",
            List.of()),

        new EntidadVistaDto(
            5L, "Refugio Night", "REFUGIO",
            "Av. Warnes 1500, Berazategui",
            "Refugio deInclusion para personas en situacion de calle.",
            "/img/mapa.jpg",
            List.of(new MetricaVistaDto("Sacos de dormir", 45, 9, 20, true)),
            20,
            "alerta",
            3,
            "fa-bed",
            List.of(
                new NecesidadResumenDto("Sacos de dormir", 45, 9, 20, true, "alerta")))));

    return "personaDonante/entidadesBeneficiarias";
  }
  @GetMapping("/incentivos")
  public String incentivos(Model model) {
    model.addAttribute("titulo", "Incentivos");
    model.addAttribute("vistaActual", "incentivos");

    model.addAttribute("categorias", List.of(
        new CategoriaDonanteDto("Colaborador", "fa-seedling", "verde", false, true),
        new CategoriaDonanteDto("Sostenedor", "fa-hand-holding-heart", "teal", false, false),
        new CategoriaDonanteDto("Transformador", "fa-crown", "dorada", false, false)));
    model.addAttribute("categoriaActual", "Colaborador");
    model.addAttribute("categoriaSiguiente", "Sostenedor");
    model.addAttribute("misionesFaltantesCategoria", 1);

    model.addAttribute("filtrosCategoriaMision", List.of("Todas", "Colaborador", "Sostenedor", "Transformador"));

    model.addAttribute("misiones", List.of(
        new MisionVistaDto(1L, "Arreglar escuela primaria",
            "Contribuí con materiales para la refacción del ala norte de la institución.",
            "Colaborador", null, 50, 50, 100, "COMPLETADA", "Donador de muebles", null),

        new MisionVistaDto(2L, "Racha solidaria",
            "Realizá al menos una donación durante 4 meses consecutivos.",
            "Colaborador", null, 2, 4, 50, "EN_PROGRESO", "Donante constante",
            "Si no realizás ninguna donación este mes, perdés el progreso acumulado."),

        new MisionVistaDto(3L, "Completitud",
            "Doná artículos de 4 categorías distintas.",
            "Sostenedor", null, 0, 4, 0, "BLOQUEADA", "Donante versátil", null),

        new MisionVistaDto(4L, "Apoyo extraordinario",
            "Contribuí a más de 40 necesidades marcadas como extraordinarias en distintas entidades.",
            "Sostenedor", null, 0, 40, 0, "BLOQUEADA", "Donador extraordinario", null),

        new MisionVistaDto(5L, "Donaciones exitosas",
            "Lográ que 10 entidades beneficiarias reciban exitosamente el total de sus necesidades.",
            "Transformador", null, 0, 10, 0, "BLOQUEADA", "Saciador de necesidades", null)));

    model.addAttribute("insignias", List.of(
        new InsigniaVistaDto(1L, "Donador de muebles", "Donaste más de 50 muebles.", "fa-couch", "dorada", true, true),
        new InsigniaVistaDto(2L, "Donante constante", "Realizaste donaciones durante 4 meses consecutivos.", "fa-fire", "naranja", false, false),
        new InsigniaVistaDto(3L, "Donante versátil", "Donaste artículos de 4 categorías distintas.", "fa-layer-group", "azul", false, false),
        new InsigniaVistaDto(4L, "Donador extraordinario", "Contribuiste a más de 40 necesidades extraordinarias.", "fa-star", "teal", false, false),
        new InsigniaVistaDto(5L, "Saciador de necesidades", "Tus donaciones saciaron completamente las necesidades de más de 10 entidades beneficiarias.", "fa-trophy", "dorada", false, false)));
    model.addAttribute("insigniasObtenidas", 1);
    model.addAttribute("insigniasTotales", 5);

    return "personaDonante/incentivos";
  }
  @GetMapping("/mapaDonaciones")
  public String mapaDonaciones(Model model) {
    model.addAttribute("titulo", "Mapa donaciones");
    model.addAttribute("vistaActual", "mapaDonaciones");

    model.addAttribute("donacionEnRuta", new DonacionVistaDto(
        1L, "3 camperas de abrigo", "Ropa", "Abrigos",
        "Donación de la campaña de invierno.", "En transporte", null, true));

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
