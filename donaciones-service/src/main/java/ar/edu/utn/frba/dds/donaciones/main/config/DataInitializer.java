package ar.edu.utn.frba.dds.donaciones.main.config;

import ar.edu.utn.frba.dds.donaciones.main.dtos.categoria.CategoriaRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.categoria.SubcategoriaRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.BienRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.CrearDonacionRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.HumanoCreateRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.JuridicoCreateRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.MedioDeContactoDTO;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.NecesidadRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.representante.RepresentanteDTO;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.TipoDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.services.CategoriaService;
import ar.edu.utn.frba.dds.donaciones.main.services.DonacionService;
import ar.edu.utn.frba.dds.donaciones.main.services.DonanteService;
import ar.edu.utn.frba.dds.donaciones.main.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.dds.donaciones.main.services.SubcategoriaService;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Humana;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.TipoPersona;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donaciones.Bien;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.categorias.Categoria;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.EstadoDeUnaDonacion;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.estadoDonaciones.TipoDeEstado;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.necesidades.TipoNecesidadRecurrente;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.entidadesBeneficiarias.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.main.repositories.CategoriaRepository;
import ar.edu.utn.frba.dds.donaciones.main.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.main.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.donaciones.main.repositories.NecesidadRepository;
import ar.edu.utn.frba.dds.donaciones.main.repositories.SubcategoriaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedData(DonanteService donanteService, 
                                    DonacionService donacionService, 
                                    EntidadBeneficiariaService entidadService,
                                    CategoriaService categoriaService,
                                    SubcategoriaService subcategoriaService,
                                    DonanteRepository donanteRepository,
                                    DonacionRepository donacionRepository,
                                    EntidadBeneficiariaRepository entidadBeneficiariaRepository,
                                    CategoriaRepository categoriaRepository,
                                    SubcategoriaRepository subcategoriaRepository,
                                    NecesidadRepository necesidadRepository,
                                    TransactionTemplate transactionTemplate) {
        // Todo el seed corre en UNA transaccion. Dos motivos:
        // 1) mantiene la sesion de Hibernate abierta, asi las entidades que se leen por
        //    repositorio siguen managed y sus colecciones LAZY se pueden inicializar;
        // 2) lo hace atomico: si algo falla no queda la base a medio sembrar, que es lo que
        //    hace que los guards "if (...isEmpty())" saltee bloques en el arranque siguiente.
        return args -> transactionTemplate.executeWithoutResult(status -> {
            // 0. Cargar Categorías y Subcategorías iniciales
            if (categoriaRepository.findAll().isEmpty()) {
                Categoria catAlimentos = new Categoria();
                catAlimentos.setNombre("Alimentos");
                categoriaRepository.save(catAlimentos);

                Subcategoria subArroz = new Subcategoria("Arroz", catAlimentos, "KG");
                subcategoriaRepository.save(subArroz);
                catAlimentos.agregarSubcategoria(subArroz);

                Subcategoria subArrozBlanco = new Subcategoria("Arroz Blanco", catAlimentos, "KG");
                subcategoriaRepository.save(subArrozBlanco);
                catAlimentos.agregarSubcategoria(subArrozBlanco);

                Subcategoria subLeche = new Subcategoria("Leche Larga Vida", catAlimentos, "L");
                subcategoriaRepository.save(subLeche);
                catAlimentos.agregarSubcategoria(subLeche);

                Categoria catVestimenta = new Categoria();
                catVestimenta.setNombre("Vestimenta");
                categoriaRepository.save(catVestimenta);

                Subcategoria subCamperas = new Subcategoria("Camperas", catVestimenta, "UNIDADES");
                subcategoriaRepository.save(subCamperas);
                catVestimenta.agregarSubcategoria(subCamperas);

                Subcategoria subRopa = new Subcategoria("Ropa", catVestimenta, "UNIDADES");
                subcategoriaRepository.save(subRopa);
                catVestimenta.agregarSubcategoria(subRopa);

                Categoria catMobiliario = new Categoria();
                catMobiliario.setNombre("Mobiliario");
                categoriaRepository.save(catMobiliario);

                Subcategoria subSillas = new Subcategoria("Sillas", catMobiliario, "UNIDADES");
                subcategoriaRepository.save(subSillas);
                catMobiliario.agregarSubcategoria(subSillas);
            }

            // 1. Cargar Donantes iniciales
            if (donanteService.obtenerTodos().isEmpty()) {
                List<MedioDeContactoDTO> contactosJuan = new ArrayList<>();
                contactosJuan.add(new MedioDeContactoDTO(TipoDeContacto.EMAIL, "juan.perez@example.com"));
                donanteService.agregarDonante(new HumanoCreateRequest("Juan", "Perez", LocalDate.of(1990, 5, 15), "Masculino", "12345678", contactosJuan));

                List<MedioDeContactoDTO> contactosUtn = new ArrayList<>();
                contactosUtn.add(new MedioDeContactoDTO(TipoDeContacto.SMS, "1144556677"));
                donanteService.agregarDonante(new JuridicoCreateRequest("UTN FRBA", "INSTITUCION", "Educación", contactosUtn, new ArrayList<>()));

                // Nuevo Donante para pruebas de Postman
                List<MedioDeContactoDTO> contactosTest = new ArrayList<>();
                contactosTest.add(new MedioDeContactoDTO(TipoDeContacto.SMS, "5491139393202"));
                contactosTest.add(new MedioDeContactoDTO(TipoDeContacto.WHATSAPP, "5491139393202"));
                donanteService.agregarDonante(new HumanoCreateRequest("Facundo", "Test", LocalDate.of(1995, 10, 10), "Masculino", "99887766", contactosTest));
            }

            // 2. Cargar Entidades y Necesidades
            if (entidadService.obtenerTodas().isEmpty()) {
                Subcategoria subArroz = subcategoriaRepository.findByNombre("Arroz").orElse(null);
                Subcategoria subSillas = subcategoriaRepository.findByNombre("Sillas").orElse(null);
                Subcategoria subCamperas = subcategoriaRepository.findByNombre("Camperas").orElse(null);
                Subcategoria subArrozBlanco = subcategoriaRepository.findByNombre("Arroz Blanco").orElse(null);

                List<MedioDeContactoDTO> contactosEntidadTest = new ArrayList<>();
                contactosEntidadTest.add(new MedioDeContactoDTO(TipoDeContacto.SMS, "5491139393202"));

                // Comedor Los Bajitos - Necesita Arroz (Recurrente) y Sillas (Extraordinaria)
                entidadService.crear(new EntidadBeneficiariaRequest("Comedor Los Bajitos", "COMEDOR", "Av. Siempreviva", 742, contactosEntidadTest, new ArrayList<>()));
                entidadService.agregarNecesidad(1L, new NecesidadRequest(subArroz != null ? subArroz.getId() : null, null, 50.0, "KG", "Necesitamos arroz para el mes.", "RECURRENTE", "P1M", LocalDate.now()));
                entidadService.agregarNecesidad(1L, new NecesidadRequest(subSillas != null ? subSillas.getId() : null, null, 30.0, "UNIDADES", "Necesitamos 30 sillas urgente.", "EXTRAORDINARIA", null, null));

                // Fundación Vida - Necesita Camperas (Extraordinaria)
                entidadService.crear(new EntidadBeneficiariaRequest("Fundacion Vida", "ONG", "Calle Falsa", 123, new ArrayList<>(), new ArrayList<>()));
                entidadService.agregarNecesidad(2L, new NecesidadRequest(subCamperas != null ? subCamperas.getId() : null, null, 100.0, "UNIDADES", "Abrigos para el invierno.", "EXTRAORDINARIA", null, null));

                List<RepresentanteDTO> representantesTest = new ArrayList<>();
                representantesTest.add(new RepresentanteDTO("Representante Test", new MedioDeContactoDTO(TipoDeContacto.SMS, "5491139393202")));
                
                entidadService.crear(new EntidadBeneficiariaRequest("Entidad de Prueba Postman", "ONG", "Calle de Prueba", 1, contactosEntidadTest, representantesTest));
                entidadService.agregarNecesidad(3L, new NecesidadRequest(subArrozBlanco != null ? subArrozBlanco.getId() : null, null, 10.0, "KG", "Necesitamos arroz para pruebas.", "EXTRAORDINARIA", null, null));
            }

            // 3. Cargar Donaciones en Depósito
            if (donacionService.obtenerTodas().isEmpty()) {
                Subcategoria subArrozBlanco = subcategoriaRepository.findByNombre("Arroz Blanco").orElse(null);
                Subcategoria subCamperas = subcategoriaRepository.findByNombre("Camperas").orElse(null);
                Subcategoria subLeche = subcategoriaRepository.findByNombre("Leche Larga Vida").orElse(null);

                // Donación 1: Arroz Blanco (Donante ID 3 para matchear con Entidad 3)
                List<BienRequest> bienesArroz = new ArrayList<>();
                bienesArroz.add(new BienRequest("Arroz Blanco", "5kg de arroz", 5.0, "KG", subArrozBlanco != null ? subArrozBlanco.getId() : null, "NUEVO", LocalDate.now().plusMonths(6), null));
                donacionService.crearDonacion(new CrearDonacionRequest(3L, "Donación de Facundo para pruebas", bienesArroz));

                // Donación 2: Camperas (Donante 2 - UTN FRBA)
                List<BienRequest> bienesRopa = new ArrayList<>();
                bienesRopa.add(new BienRequest("Camperas", "Camperas de abrigo", 20.0, "UNIDADES", subCamperas != null ? subCamperas.getId() : null, "USADO", null, null));
                donacionService.crearDonacion(new CrearDonacionRequest(2L, "Ropa de invierno", bienesRopa));

                // Donación 3: Leche Larga Vida (asignada a Entidad 1L, estado LISTA_PARA_ENTREGAR).
                // Los ids los asigna la base (IDENTITY). Fijarlos a mano hace que Spring Data
                // considere la entidad detached y haga merge sobre una fila que no existe.
                Donante donanteLeche = new Donante();
                Humana datosHumana = new Humana();
                datosHumana.setNombre("Juan");
                datosHumana.setApellido("Leche");
                donanteLeche.setDatosDePersonaHumana(datosHumana);
                donanteLeche.setTipoPersona(TipoPersona.HUMANA);
                donanteLeche.agregarContacto(new MedioDeContacto(TipoDeContacto.EMAIL, "donante.leche@example.com", true));
                donanteRepository.save(donanteLeche);

                Donacion donacionLeche = new Donacion();
                donacionLeche.setIdDonante(donanteLeche.getId());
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

                donacionLeche.agregarEstado(new EstadoDeUnaDonacion(TipoDeEstado.DEPOSITO, LocalDate.now(), "Donación en depósito", "Sistema"));
                donacionLeche.agregarEstado(new EstadoDeUnaDonacion(TipoDeEstado.ASIGNACION_REALIZADA, LocalDate.now(), "Asignación realizada", "Sistema"));
                donacionLeche.agregarEstado(new EstadoDeUnaDonacion(TipoDeEstado.LISTA_PARA_ENTREGAR, LocalDate.now(), "Listo para entregar", "Sistema"));

                // Asociar con Entidad 1L
                Optional<EntidadBeneficiaria> entidadOpt = entidadBeneficiariaRepository.findById(1L);
                if (entidadOpt.isPresent()) {
                    EntidadBeneficiaria entidad = entidadOpt.get();
                    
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
                    // agregarNecesidad ya sincroniza las dos puntas de la relacion.
                    entidad.agregarNecesidad(necesidadLeche);

                    // Hay que persistirla ANTES de referenciarla desde la donacion:
                    // Donacion.necesidad es @OneToOne sin cascade, asi que si al flush
                    // apunta a una instancia transient, Hibernate aborta.
                    necesidadRepository.save(necesidadLeche);

                    donacionLeche.asignarNecesidad(necesidadLeche);
                    System.out.println(donacionLeche);
                    entidad.agregarDonacion(donacionLeche);
                    // Ojo: nada de entidadBeneficiariaRepository.save(entidad) aca. Dentro de la
                    // transaccion "entidad" esta managed, sus cambios se flushean solos, y save()
                    // sobre una entidad managed hace merge(), que COPIA el grafo: persistiria
                    // duplicados de necesidadLeche y donacionLeche y dejaria los originales sueltos.
                }

                donacionRepository.save(donacionLeche);
            }

            // 4. FORZAR MATCHMAKING INICIAL
            System.out.println("Ejecutando Matchmaking inicial para precargar sugerencias...");
            donacionService.realizarMatcheoDonaciones();

            System.out.println("Data Seeding completed: Categories, Subcategories, Donors, Entities, Donations and SugerenciasMatch added.");
        });
    }
}
