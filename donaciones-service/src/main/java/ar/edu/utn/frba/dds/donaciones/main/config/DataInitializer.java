package ar.edu.utn.frba.dds.donaciones.main.config;

import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.BienRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.CrearDonacionRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.DonanteResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.HumanoCreateRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.JuridicoCreateRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.MedioDeContactoDTO;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.NecesidadRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.representante.RepresentanteDTO;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Categoria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.TipoDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Bien;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Humana;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.EstadoDeUnaDonacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.TipoDeEstado;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.TipoNecesidadRecurrente;
import ar.edu.utn.frba.dds.donaciones.main.repositories.CategoriaRepository;
import ar.edu.utn.frba.dds.donaciones.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.main.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.main.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.donaciones.main.repositories.NecesidadRepository;
import ar.edu.utn.frba.dds.donaciones.main.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.dds.donaciones.main.services.CategoriaService;
import ar.edu.utn.frba.dds.donaciones.main.services.DonacionService;
import ar.edu.utn.frba.dds.donaciones.main.services.DonanteService;
import ar.edu.utn.frba.dds.donaciones.main.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.dds.donaciones.main.services.SubcategoriaService;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

  @Bean
  public CommandLineRunner seedData(
      DonanteService donanteService,
      DonacionService donacionService,
      EntidadBeneficiariaService entidadService,
      CategoriaService categoriaService,
      SubcategoriaService subcategoriaService,
      DonanteRepository donanteRepository,
      DonacionRepository donacionRepository,
      EntidadBeneficiariaRepository entidadBeneficiariaRepository,
      NecesidadRepository necesidadRepository,
      CategoriaRepository categoriaRepository,
      SubcategoriaRepository subcategoriaRepository) {
    return args -> {
      // 0. Categorías y subcategorías (idempotente por nombre)
      Categoria catAlimentos = getOrCreateCategoria(categoriaRepository, "Alimentos");
      Subcategoria subArroz =
          getOrCreateSubcategoria(subcategoriaRepository, "Arroz", catAlimentos, "KG");
      Subcategoria subArrozBlanco =
          getOrCreateSubcategoria(subcategoriaRepository, "Arroz Blanco", catAlimentos, "KG");
      Subcategoria subLeche =
          getOrCreateSubcategoria(subcategoriaRepository, "Leche Larga Vida", catAlimentos, "L");

      Categoria catVestimenta = getOrCreateCategoria(categoriaRepository, "Vestimenta");
      Subcategoria subCamperas =
          getOrCreateSubcategoria(subcategoriaRepository, "Camperas", catVestimenta, "UNIDADES");
      getOrCreateSubcategoria(subcategoriaRepository, "Ropa", catVestimenta, "UNIDADES");

      Categoria catMobiliario = getOrCreateCategoria(categoriaRepository, "Mobiliario");
      Subcategoria subSillas =
          getOrCreateSubcategoria(subcategoriaRepository, "Sillas", catMobiliario, "UNIDADES");

      // 1. Donantes (idempotente por nombre mapeado)
      Long idJuan = findDonanteId(donanteService, "Juan Perez");
      if (idJuan == null) {
        List<MedioDeContactoDTO> contactosJuan = new ArrayList<>();
        contactosJuan.add(new MedioDeContactoDTO(TipoDeContacto.EMAIL, "juan.perez@example.com"));
        DonanteResponse creado =
            donanteService.agregarDonante(
                new HumanoCreateRequest(
                    "Juan",
                    "Perez",
                    LocalDate.of(1990, 5, 15),
                    "Masculino",
                    "12345678",
                    contactosJuan));
        idJuan = creado.id();
      }

      Long idUtn = findDonanteId(donanteService, "UTN FRBA");
      if (idUtn == null) {
        List<MedioDeContactoDTO> contactosUtn = new ArrayList<>();
        contactosUtn.add(new MedioDeContactoDTO(TipoDeContacto.SMS, "1144556677"));
        DonanteResponse creado =
            donanteService.agregarDonante(
                new JuridicoCreateRequest(
                    "UTN FRBA", "INSTITUCION", "Educación", contactosUtn, new ArrayList<>()));
        idUtn = creado.id();
      }

      Long idFacundo = findDonanteId(donanteService, "Facundo Test");
      if (idFacundo == null) {
        List<MedioDeContactoDTO> contactosTest = new ArrayList<>();
        contactosTest.add(new MedioDeContactoDTO(TipoDeContacto.SMS, "5491139393202"));
        contactosTest.add(new MedioDeContactoDTO(TipoDeContacto.WHATSAPP, "5491139393202"));
        DonanteResponse creado =
            donanteService.agregarDonante(
                new HumanoCreateRequest(
                    "Facundo",
                    "Test",
                    LocalDate.of(1995, 10, 10),
                    "Masculino",
                    "99887766",
                    contactosTest));
        idFacundo = creado.id();
      }

      // 2. Entidades y necesidades (idempotente por razón social, IDs dinámicos)
      Long idBajitos = findEntidadId(entidadService, "Comedor Los Bajitos");
      if (idBajitos == null) {
        List<MedioDeContactoDTO> contactosEntidad = new ArrayList<>();
        contactosEntidad.add(new MedioDeContactoDTO(TipoDeContacto.SMS, "5491139393202"));
        EntidadBeneficiariaResponse creada =
            entidadService.crear(
                new EntidadBeneficiariaRequest(
                    "Comedor Los Bajitos",
                    "COMEDOR",
                    "Av. Siempreviva",
                    742,
                    contactosEntidad,
                    new ArrayList<>()));
        idBajitos = creada.id();
        entidadService.agregarNecesidad(
            idBajitos,
            new NecesidadRequest(
                subArroz.getId(),
                null,
                50.0,
                "KG",
                "Necesitamos arroz para el mes.",
                "RECURRENTE",
                "P1M",
                LocalDate.now()));
        entidadService.agregarNecesidad(
            idBajitos,
            new NecesidadRequest(
                subSillas.getId(),
                null,
                30.0,
                "UNIDADES",
                "Necesitamos 30 sillas urgente.",
                "EXTRAORDINARIA",
                null,
                null));
      }

      Long idVida = findEntidadId(entidadService, "Fundacion Vida");
      if (idVida == null) {
        EntidadBeneficiariaResponse creada =
            entidadService.crear(
                new EntidadBeneficiariaRequest(
                    "Fundacion Vida",
                    "ONG",
                    "Calle Falsa",
                    123,
                    new ArrayList<>(),
                    new ArrayList<>()));
        idVida = creada.id();
        entidadService.agregarNecesidad(
            idVida,
            new NecesidadRequest(
                subCamperas.getId(),
                null,
                100.0,
                "UNIDADES",
                "Abrigos para el invierno.",
                "EXTRAORDINARIA",
                null,
                null));
      }

      Long idPostman = findEntidadId(entidadService, "Entidad de Prueba Postman");
      if (idPostman == null) {
        List<MedioDeContactoDTO> contactosEntidadTest = new ArrayList<>();
        contactosEntidadTest.add(new MedioDeContactoDTO(TipoDeContacto.SMS, "5491139393202"));
        List<RepresentanteDTO> representantesTest = new ArrayList<>();
        representantesTest.add(
            new RepresentanteDTO(
                "Representante Test", new MedioDeContactoDTO(TipoDeContacto.SMS, "5491139393202")));
        EntidadBeneficiariaResponse creada =
            entidadService.crear(
                new EntidadBeneficiariaRequest(
                    "Entidad de Prueba Postman",
                    "ONG",
                    "Calle de Prueba",
                    1,
                    contactosEntidadTest,
                    representantesTest));
        idPostman = creada.id();
        entidadService.agregarNecesidad(
            idPostman,
            new NecesidadRequest(
                subArrozBlanco.getId(),
                null,
                10.0,
                "KG",
                "Necesitamos arroz para pruebas.",
                "EXTRAORDINARIA",
                null,
                null));
      }

      // 3. Donaciones en depósito (solo si la tabla está vacía)
      if (donacionService.obtenerTodas().isEmpty()) {
        List<BienRequest> bienesArroz = new ArrayList<>();
        bienesArroz.add(
            new BienRequest(
                "Arroz Blanco",
                "5kg de arroz",
                5.0,
                "KG",
                subArrozBlanco.getId(),
                "NUEVO",
                LocalDate.now().plusMonths(6),
                null));
        donacionService.crearDonacion(
            new CrearDonacionRequest(idFacundo, "Donación de Facundo para pruebas", bienesArroz));

        List<BienRequest> bienesRopa = new ArrayList<>();
        bienesRopa.add(
            new BienRequest(
                "Camperas",
                "Camperas de abrigo",
                20.0,
                "UNIDADES",
                subCamperas.getId(),
                "USADO",
                null,
                null));
        donacionService.crearDonacion(
            new CrearDonacionRequest(idUtn, "Ropa de invierno", bienesRopa));

        // Donante extra para la donación de leche (sin ID hardcodeado)
        Long idLeche = findDonanteId(donanteService, "Juan Leche");
        if (idLeche == null) {
          Donante donanteLeche = new Donante();
          Humana datosHumana = new Humana();
          datosHumana.setNombre("Juan");
          datosHumana.setApellido("Leche");
          donanteLeche.setDatosDePersonaHumana(datosHumana);
          donanteLeche.agregarContacto(
              new MedioDeContacto(TipoDeContacto.EMAIL, "donante.leche@example.com", true));
          idLeche = donanteRepository.save(donanteLeche).getId();
        }

        Donacion donacionLeche = new Donacion();
        donacionLeche.setIdDonante(idLeche);
        donacionLeche.setFechaDeCreacion(LocalDate.now());
        donacionLeche.setDescripcionGeneral("Donación de Leche Larga Vida");
        donacionLeche.setSubcategoria(subLeche);

        Bien bienLeche = new Bien();
        bienLeche.setNombre("Leche Larga Vida");
        bienLeche.setDescripcion("Leche Larga Vida");
        bienLeche.setCantidad(20.0);
        bienLeche.setUnidadDeMedida(subLeche != null ? subLeche.getUnidadDeMedida() : "L");
        bienLeche.setSubcategoria(subLeche);
        bienLeche.setFechaVencimiento(LocalDate.now().plusMonths(3));
        donacionLeche.agregarBien(bienLeche);

        donacionLeche.agregarEstado(
            new EstadoDeUnaDonacion(
                TipoDeEstado.DEPOSITO, LocalDate.now(), "Donación en depósito", "Sistema"));
        donacionLeche.agregarEstado(
            new EstadoDeUnaDonacion(
                TipoDeEstado.ASIGNACION_REALIZADA,
                LocalDate.now(),
                "Asignación realizada",
                "Sistema"));
        donacionLeche.agregarEstado(
            new EstadoDeUnaDonacion(
                TipoDeEstado.LISTA_PARA_ENTREGAR,
                LocalDate.now(),
                "Listo para entregar",
                "Sistema"));

        // Se guarda la necesidad directo por repositorio (sin tocar las colecciones lazy de la
        // entidad detached) y luego se linkea la donación. El FK lo escribe el lado dueño.
        EntidadBeneficiaria entidad =
            entidadBeneficiariaRepository.findById(idBajitos).orElse(null);
        if (entidad != null) {
          Necesidad necesidadLeche = new Necesidad();
          necesidadLeche.setCantidad(20.0);
          necesidadLeche.setCantidadDonadaTotal(20.0);
          necesidadLeche.setFechaCreacion(LocalDate.now());
          necesidadLeche.setDescripcion("Necesidad de leche");
          necesidadLeche.setTipoDeNecesidad(new TipoNecesidadRecurrente());
          necesidadLeche.setSubcategoria(subLeche);
          necesidadLeche.setUnidadDeMedida(subLeche != null ? subLeche.getUnidadDeMedida() : "L");
          necesidadLeche.setPeriodoCorrespondiente(Period.ofMonths(1));
          necesidadLeche.setInicioRecurrencia(LocalDate.now());
          necesidadLeche.setEntidadBeneficiaria(entidad);

          Necesidad guardada = necesidadRepository.save(necesidadLeche);
          donacionLeche.setNecesidad(guardada);
        }

        donacionRepository.save(donacionLeche);
      }

      // 4. Matchmaking inicial
      System.out.println("Ejecutando Matchmaking inicial para precargar sugerencias...");
      donacionService.realizarMatcheoDonaciones();

      System.out.println("Data Seeding completed.");
    };
  }

  private Categoria getOrCreateCategoria(CategoriaRepository repository, String nombre) {
    return repository
        .findByNombre(nombre)
        .orElseGet(
            () -> {
              Categoria categoria = new Categoria();
              categoria.setNombre(nombre);
              return repository.save(categoria);
            });
  }

  private Subcategoria getOrCreateSubcategoria(
      SubcategoriaRepository repository, String nombre, Categoria categoria, String unidad) {
    return repository
        .findByNombre(nombre)
        .orElseGet(
            () -> {
              Subcategoria subcategoria = new Subcategoria(nombre, categoria, unidad);
              return repository.save(subcategoria);
            });
  }

  private Long findDonanteId(DonanteService donanteService, String nombre) {
    return donanteService.obtenerTodos().stream()
        .filter(d -> d.nombre() != null && d.nombre().equalsIgnoreCase(nombre))
        .map(DonanteResponse::id)
        .findFirst()
        .orElse(null);
  }

  private Long findEntidadId(EntidadBeneficiariaService entidadService, String razonSocial) {
    return entidadService.obtenerTodas().stream()
        .filter(e -> e.razonSocial() != null && e.razonSocial().equalsIgnoreCase(razonSocial))
        .map(EntidadBeneficiariaResponse::id)
        .findFirst()
        .orElse(null);
  }
}
