package ar.edu.utn.frba.dds.donaciones.main.config;

import ar.edu.utn.frba.dds.donaciones.main.dtos.categoria.CategoriaRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.categoria.SubcategoriaRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.BienRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donacion.CrearDonacionRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.HumanoCreateRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.JuridicoCreateRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.MedioDeContactoDTO;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.DonanteResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.dds.donaciones.main.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;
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
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.IncentivosClient;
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
                                    IncentivosClient incentivosClient,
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
            DonanteResponse dJuan = null;
            DonanteResponse dUtn = null;
            DonanteResponse dFacundo = null;
            if (donanteService.obtenerTodos().isEmpty()) {
                List<MedioDeContactoDTO> contactosJuan = new ArrayList<>();
                contactosJuan.add(new MedioDeContactoDTO(TipoDeContacto.EMAIL, "juan.perez@example.com"));
                dJuan = donanteService.agregarDonante(new HumanoCreateRequest("Juan", "Perez", LocalDate.of(1990, 5, 15), "Masculino", "12345678", contactosJuan));

                List<MedioDeContactoDTO> contactosUtn = new ArrayList<>();
                contactosUtn.add(new MedioDeContactoDTO(TipoDeContacto.SMS, "1144556677"));
                dUtn = donanteService.agregarDonante(new JuridicoCreateRequest("UTN FRBA", "INSTITUCION", "Educación", contactosUtn, new ArrayList<>()));

                // Nuevo Donante para pruebas de Postman
                List<MedioDeContactoDTO> contactosTest = new ArrayList<>();
                contactosTest.add(new MedioDeContactoDTO(TipoDeContacto.SMS, "5491139393202"));
                contactosTest.add(new MedioDeContactoDTO(TipoDeContacto.WHATSAPP, "5491139393202"));
                dFacundo = donanteService.agregarDonante(new HumanoCreateRequest("Facundo", "Test", LocalDate.of(1995, 10, 10), "Masculino", "99887766", contactosTest));
            } else {
                List<DonanteResponse> donantes = donanteService.obtenerTodos();
                if (donantes.size() > 0) dJuan = donantes.get(0);
                if (donantes.size() > 1) dUtn = donantes.get(1);
                if (donantes.size() > 2) dFacundo = donantes.get(2);
            }

            // 2. Cargar Entidades y Necesidades
            EntidadBeneficiariaResponse eb1 = null;
            EntidadBeneficiariaResponse eb2 = null;
            EntidadBeneficiariaResponse eb3 = null;
            if (entidadService.obtenerTodas().isEmpty()) {
                Subcategoria subArroz = subcategoriaRepository.findByNombre("Arroz").orElse(null);
                Subcategoria subSillas = subcategoriaRepository.findByNombre("Sillas").orElse(null);
                Subcategoria subCamperas = subcategoriaRepository.findByNombre("Camperas").orElse(null);
                Subcategoria subArrozBlanco = subcategoriaRepository.findByNombre("Arroz Blanco").orElse(null);

                List<MedioDeContactoDTO> contactosEntidadTest = new ArrayList<>();
                contactosEntidadTest.add(new MedioDeContactoDTO(TipoDeContacto.SMS, "5491139393202"));

                // Comedor Los Bajitos - Necesita Arroz (Recurrente) y Sillas (Extraordinaria)
                eb1 = entidadService.crear(new EntidadBeneficiariaRequest("Comedor Los Bajitos", "COMEDOR", "Av. Medrano", 951, contactosEntidadTest, new ArrayList<>()));
                entidadService.agregarNecesidad(eb1.id(), new NecesidadRequest(subArroz != null ? subArroz.getId() : null, null, 50.0, "KG", "Necesitamos arroz para el mes.", "RECURRENTE", "P1M", LocalDate.now()));
                entidadService.agregarNecesidad(eb1.id(), new NecesidadRequest(subSillas != null ? subSillas.getId() : null, null, 30.0, "UNIDADES", "Necesitamos 30 sillas urgente.", "EXTRAORDINARIA", null, null));

                // Fundación Vida - Necesita Camperas (Extraordinaria)
                eb2 = entidadService.crear(new EntidadBeneficiariaRequest("Fundacion Vida", "ONG", "Calle Falsa", 123, new ArrayList<>(), new ArrayList<>()));
                entidadService.agregarNecesidad(eb2.id(), new NecesidadRequest(subCamperas != null ? subCamperas.getId() : null, null, 100.0, "UNIDADES", "Abrigos para el invierno.", "EXTRAORDINARIA", null, null));

                List<RepresentanteDTO> representantesTest = new ArrayList<>();
                representantesTest.add(new RepresentanteDTO("Representante Test", new MedioDeContactoDTO(TipoDeContacto.SMS, "5491139393202")));
                
                eb3 = entidadService.crear(new EntidadBeneficiariaRequest("Entidad de Prueba Postman", "ONG", "Calle de Prueba", 1, contactosEntidadTest, representantesTest));
                entidadService.agregarNecesidad(eb3.id(), new NecesidadRequest(subArrozBlanco != null ? subArrozBlanco.getId() : null, null, 10.0, "KG", "Necesitamos arroz para pruebas.", "EXTRAORDINARIA", null, null));
            } else {
                List<EntidadBeneficiariaResponse> entidades = entidadService.obtenerTodas();
                if (entidades.size() > 0) eb1 = entidades.get(0);
                if (entidades.size() > 1) eb2 = entidades.get(1);
                if (entidades.size() > 2) eb3 = entidades.get(2);
            }

            // 3. Cargar Donaciones en Depósito
            if (donacionService.obtenerTodas().isEmpty()) {
                Subcategoria subArrozBlanco = subcategoriaRepository.findByNombre("Arroz Blanco").orElse(null);
                Subcategoria subCamperas = subcategoriaRepository.findByNombre("Camperas").orElse(null);
                Subcategoria subLeche = subcategoriaRepository.findByNombre("Leche Larga Vida").orElse(null);

                // Donación 1: Arroz Blanco (Donante ID Facundo para matchear con Entidad eb3)
                Long idDonanteFacundo = dFacundo != null ? dFacundo.id() : 3L;
                List<BienRequest> bienesArroz = new ArrayList<>();
                bienesArroz.add(new BienRequest("Arroz Blanco", "5kg de arroz", 5.0, "KG", subArrozBlanco != null ? subArrozBlanco.getId() : null, "NUEVO", LocalDate.now().plusMonths(6), null));
                donacionService.crearDonacion(new CrearDonacionRequest(idDonanteFacundo, "Donación de Facundo para pruebas", bienesArroz));

                // Donación 2: Camperas (Donante UTN FRBA)
                Long idDonanteUtn = dUtn != null ? dUtn.id() : 2L;
                List<BienRequest> bienesRopa = new ArrayList<>();
                bienesRopa.add(new BienRequest("Camperas", "Camperas de abrigo", 20.0, "UNIDADES", subCamperas != null ? subCamperas.getId() : null, "USADO", null, null));
                donacionService.crearDonacion(new CrearDonacionRequest(idDonanteUtn, "Ropa de invierno", bienesRopa));

                // Donación 3: Leche Larga Vida (asignada a Entidad eb1, estado LISTA_PARA_ENTREGAR).
                List<MedioDeContactoDTO> contactosLeche = new ArrayList<>();
                contactosLeche.add(new MedioDeContactoDTO(TipoDeContacto.EMAIL, "donante.leche@example.com"));
                DonanteResponse dLeche = donanteService.agregarDonante(new HumanoCreateRequest("Juan", "Leche", LocalDate.of(1985, 3, 20), "Masculino", "11223344", contactosLeche));

                Donacion donacionLeche = new Donacion();
                donacionLeche.setIdDonante(dLeche.id());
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

                // Asociar con Entidad eb1
                Long idEntidadAsociar = eb1 != null ? eb1.id() : null;
                Optional<EntidadBeneficiaria> entidadOpt = idEntidadAsociar != null ? entidadBeneficiariaRepository.findById(idEntidadAsociar) : entidadBeneficiariaRepository.findAll().stream().findFirst();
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

                    donacionLeche.setNecesidad(necesidadLeche);
                    entidad.agregarDonacion(donacionLeche);
                    // Ojo: nada de entidadBeneficiariaRepository.save(entidad) aca. Dentro de la
                    // transaccion "entidad" esta managed, sus cambios se flushean solos, y save()
                    // sobre una entidad managed hace merge(), que COPIA el grafo: persistiria
                    // duplicados de necesidadLeche y donacionLeche y dejaria los originales sueltos.
                }

                donacionRepository.save(donacionLeche);

                // Notificar donación 3 a Incentivos para mantener sincronía entre microservicios
                String subcatLecheNombre = subLeche != null ? subLeche.getNombre() : "Leche Larga Vida";
                String catLecheNombre = (subLeche != null && subLeche.getCategoria() != null) ? subLeche.getCategoria().getNombre() : "Alimentos";
                incentivosClient.agregarDonacion(
                        donacionLeche.getId(),
                        dLeche.id(),
                        20.0,
                        subcatLecheNombre,
                        catLecheNombre,
                        donacionLeche.getFechaDeCreacion(),
                        idEntidadAsociar
                );
            }

            // 4. FORZAR MATCHMAKING INICIAL
            System.out.println("Ejecutando Matchmaking inicial para precargar sugerencias...");
            donacionService.realizarMatcheoDonaciones();

            System.out.println("Data Seeding completed: Categories, Subcategories, Donors, Entities, Donations and SugerenciasMatch added.");
        });
    }
}
