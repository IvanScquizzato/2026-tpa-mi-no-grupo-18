package ar.edu.utn.frba.dds.logistica.main.config;

import ar.edu.utn.frba.dds.logistica.main.dtos.camion.CamionRequest;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.MedioDeContacto;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.TipoDeContacto;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.DonacionEnEntrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.TipoDeEstadoDonacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.EstadoEntrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.entrega.TipoDeEstadoEntrega;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Camion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.EstadoDeLaRuta;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Parada;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.Ruta;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.transporte.TipoDeEstadoRuta;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion.Ciudad;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion.Direccion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion.Pais;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion.Provincia;
import ar.edu.utn.frba.dds.logistica.main.repositories.CamionRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.RutaRepository;
import ar.edu.utn.frba.dds.logistica.main.services.CamionService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

        private final CamionService camionService;
        private final CamionRepository camionRepository;
        private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
        private final DonacionRepository donacionRepository;
        private final EntregaRepository entregaRepository;
        private final RutaRepository rutaRepository;

        public DataInitializer(CamionService camionService,
                               CamionRepository camionRepository,
                               EntidadBeneficiariaRepository entidadBeneficiariaRepository,
                               DonacionRepository donacionRepository,
                               EntregaRepository entregaRepository,
                               RutaRepository rutaRepository) {
                this.camionService = camionService;
                this.camionRepository = camionRepository;
                this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
                this.donacionRepository = donacionRepository;
                this.entregaRepository = entregaRepository;
                this.rutaRepository = rutaRepository;
        }

        @Override
        public void run(String... args) throws Exception {
                System.out.println("Iniciando DataInitializer de Logística...");

                // 1. CAMIONES
                List<Camion> camionesExistentes = camionRepository.findAll();
                Camion camionAbc = camionesExistentes.stream().filter(c -> "ABC-123".equalsIgnoreCase(c.getPatente())).findFirst().orElse(null);
                if (camionAbc == null) {
                        System.out.println("Cargando camión ABC-123...");
                        camionService.agregarCamion(new CamionRequest(
                                        "ABC-123",
                                        5000.0,
                                        20.0,
                                        3.5,
                                        "Juan Pérez",
                                        "Av. Medrano 951, CABA",
                                        -34.5985,
                                        -58.4201,
                                        4L));
                } else if (camionAbc.getIdUsuario() == null) {
                        System.out.println("Asignando idUsuario 4 al camión ABC-123...");
                        camionAbc.setIdUsuario(4L);
                        camionRepository.guardar(camionAbc);
                }

                boolean existeDef = camionesExistentes.stream().anyMatch(c -> "DEF-456".equalsIgnoreCase(c.getPatente()));
                if (!existeDef) {
                        System.out.println("Cargando camión DEF-456...");
                        camionService.agregarCamion(new CamionRequest(
                                        "DEF-456",
                                        1500.0,
                                        8.0,
                                        2.2,
                                        "Ana García",
                                        "Campus UTN, Mozart 2300, CABA",
                                        -34.6593,
                                        -58.4682));
                }

                // 2. ENTIDADES BENEFICIARIAS
                if (entidadBeneficiariaRepository.findAll().isEmpty()) {
                        System.out.println("Cargando entidades beneficiarias iniciales...");
                        Pais argentina = new Pais("Argentina", "AR");
                        Provincia caba = new Provincia("Ciudad Autónoma de Buenos Aires", argentina);
                        Provincia pba = new Provincia("Buenos Aires", argentina);

                        Ciudad ciudadCaba = new Ciudad("CABA", caba);
                        Ciudad banfield = new Ciudad("Banfield", pba);

                        EntidadBeneficiaria comedorLosPibes = new EntidadBeneficiaria();
                        comedorLosPibes.setId(1L);
                        comedorLosPibes.setRazonSocial("Comedor Los Pibes");
                        Direccion direccionLosPibes = new Direccion("Av. Medrano", 951, ciudadCaba, -34.598414, -58.420215);
                        comedorLosPibes.setDireccion(direccionLosPibes);
                        comedorLosPibes.agregarContacto(new MedioDeContacto("lospibes@gmail.com", TipoDeContacto.EMAIL));
                        comedorLosPibes.agregarContacto(new MedioDeContacto("+5491123456789", TipoDeContacto.WHATSAPP));

                        EntidadBeneficiaria merenderoSolNaciente = new EntidadBeneficiaria();
                        merenderoSolNaciente.setId(2L);
                        merenderoSolNaciente.setRazonSocial("Merendero Sol Naciente");
                        Direccion direccionSolNaciente = new Direccion("Maipú", 250, banfield, -34.744410, -58.396112);
                        merenderoSolNaciente.setDireccion(direccionSolNaciente);
                        merenderoSolNaciente.agregarContacto(new MedioDeContacto("1144445555", TipoDeContacto.SMS));

                        entidadBeneficiariaRepository.guardar(comedorLosPibes);
                        entidadBeneficiariaRepository.guardar(merenderoSolNaciente);
                        System.out.println("2 Entidades beneficiarias creadas.");
                } else {
                        System.out.println("Entidades beneficiarias ya existentes.");
                }

                // 3. DONACIONES
                if (donacionRepository.findAll().isEmpty()) {
                        System.out.println("Cargando donaciones iniciales...");
                        Donacion donacionLeche = new Donacion(
                                        101L, 50L, "Leche Larga Vida", 20.0,
                                        LocalDate.now().plusMonths(3), 20.5, 0.05, 1L,
                                        TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR);

                        Donacion donacionFideos = new Donacion(
                                        102L, 51L, "Fideos secos", 50.0,
                                        LocalDate.now().plusDays(5), 25.0, 0.1, 1L, TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR);

                        Donacion donacionCarne = new Donacion(
                                        103L, 52L, "Carne Congelada", 10.0,
                                        LocalDate.now().minusDays(2), 10.0, 0.08, 2L, TipoDeEstadoDonacion.PENDIENTE_DE_PESAJE);

                        Donacion donacionArroz = new Donacion(
                                        104L, 53L, "Arroz Blanco", 100.0,
                                        null, 100.0, 0.5, 2L, TipoDeEstadoDonacion.PENDIENTE_DE_PESAJE);

                        donacionRepository.guardar(donacionLeche);
                        donacionRepository.guardar(donacionFideos);
                        donacionRepository.guardar(donacionCarne);
                        donacionRepository.guardar(donacionArroz);
                        System.out.println("4 Donaciones creadas.");
                } else {
                        System.out.println("Donaciones ya existentes.");
                }

                // 4. ENTREGAS Y RUTAS ASOCIADAS A LOS CAMIONES
                if (rutaRepository.findAll().isEmpty()) {
                        System.out.println("Cargando rutas y entregas iniciales...");

                        // Entrega 1 -> Para Comedor Los Pibes
                        Entrega entrega1 = new Entrega();
                        entrega1.setId(1L);
                        entrega1.setDireccionEntidad("Av. Medrano 951, CABA");
                        entrega1.setRazonSocialEntidadBeneficiaria("Comedor Los Pibes");
                        entrega1.setLatitud(-34.598414);
                        entrega1.setLongitud(-58.420215);
                        entrega1.setFueRecibidoPorLaEntidad(false);
                        entrega1.agregarDonacion(new DonacionEnEntrega(101L, "Leche Larga Vida", 20.0, 20.5, 1L));
                        entrega1.agregarDonacion(new DonacionEnEntrega(102L, "Fideos secos", 50.0, 25.0, 1L));
                        entrega1.agregarEstado(new EstadoEntrega("Asignada a ruta", LocalDate.now(), TipoDeEstadoEntrega.PENDIENTE));
                        entregaRepository.guardar(entrega1);

                        Parada parada1 = new Parada(1L, 1, LocalDateTime.now().plusHours(2), entrega1);

                        Ruta ruta1 = new Ruta(
                                        1L,
                                        12.5,
                                        LocalDateTime.now().plusHours(1),
                                        null,
                                        List.of(parada1),
                                        List.of(new EstadoDeLaRuta(LocalDate.now(), TipoDeEstadoRuta.RUTA_ASIGNADA))
                        );
                        rutaRepository.guardar(ruta1);

                        // Entrega 2 -> Para Merendero Sol Naciente
                        Entrega entrega2 = new Entrega();
                        entrega2.setId(2L);
                        entrega2.setDireccionEntidad("Maipú 250, Banfield");
                        entrega2.setRazonSocialEntidadBeneficiaria("Merendero Sol Naciente");
                        entrega2.setLatitud(-34.744410);
                        entrega2.setLongitud(-58.396112);
                        entrega2.setFueRecibidoPorLaEntidad(false);
                        entrega2.agregarDonacion(new DonacionEnEntrega(103L, "Carne Congelada", 10.0, 10.0, 2L));
                        entrega2.agregarEstado(new EstadoEntrega("Asignada a ruta", LocalDate.now(), TipoDeEstadoEntrega.PENDIENTE));
                        entregaRepository.guardar(entrega2);

                        Parada parada2 = new Parada(2L, 1, LocalDateTime.now().plusHours(3), entrega2);

                        Ruta ruta2 = new Ruta(
                                        2L,
                                        22.0,
                                        LocalDateTime.now().plusHours(1),
                                        null,
                                        List.of(parada2),
                                        List.of(new EstadoDeLaRuta(LocalDate.now(), TipoDeEstadoRuta.RUTA_ASIGNADA))
                        );
                        rutaRepository.guardar(ruta2);

                        // Asignar rutas a los camiones si existen
                        List<Camion> camiones = camionRepository.findAll();
                        for (Camion c : camiones) {
                                boolean sinRutas = c.getRutas() == null || c.getRutas().isEmpty();
                                if ("ABC-123".equalsIgnoreCase(c.getPatente()) && sinRutas) {
                                        c.agregarRuta(ruta1);
                                        camionRepository.guardar(c);
                                } else if ("DEF-456".equalsIgnoreCase(c.getPatente()) && sinRutas) {
                                        c.agregarRuta(ruta2);
                                        camionRepository.guardar(c);
                                }
                        }
                        System.out.println("Rutas y entregas vinculadas a los camiones.");
                } else {
                        System.out.println("Rutas ya existentes.");
                }

                // 5. DONACIÓN LISTA PARA GENERAR RUTA CON LA API DE LA FACULTAD
                Long idDonacionPrueba = 200L;
                Donacion donacionPrueba = donacionRepository.findById(idDonacionPrueba).orElse(null);
                if (donacionPrueba == null) {
                        System.out.println("Cargando donación de prueba lista para planificar...");
                        donacionPrueba = new Donacion(
                                        idDonacionPrueba,
                                        50L,
                                        "Alimentos no perecederos",
                                        30.0,
                                        LocalDate.now().plusMonths(6),
                                        25.0,
                                        0.15,
                                        1L,
                                        TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR);
                        donacionRepository.guardar(donacionPrueba);
                }

                EntidadBeneficiaria entidad = entidadBeneficiariaRepository.findById(1L).orElse(null);
                if (entidad != null) {
                        boolean yaAsignada = entidad.getDonacionesAsignadas().stream()
                                        .anyMatch(d -> d.getId().equals(idDonacionPrueba));
                        if (!yaAsignada) {
                                entidad.agregarDonacionAsignada(donacionPrueba);
                                entidadBeneficiariaRepository.guardar(entidad);
                                System.out.println("Donación 200 asignada a " + entidad.getRazonSocial() + " lista para ser planificada.");
                        }
                }

                System.out.println("DataInitializer completado.");
        }
}
