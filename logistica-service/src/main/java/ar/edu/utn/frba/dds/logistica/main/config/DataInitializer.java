package ar.edu.utn.frba.dds.logistica.main.config;

import ar.edu.utn.frba.dds.logistica.main.dtos.camion.CamionRequest;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.MedioDeContacto;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.TipoDeContacto;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.TipoDeEstadoDonacion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion.Ciudad;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion.Direccion;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion.Pais;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.ubicacion.Provincia;
import ar.edu.utn.frba.dds.logistica.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.logistica.main.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.logistica.main.services.CamionService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

        private final CamionService camionService;
        private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
        private final DonacionRepository donacionRepository;

        public DataInitializer(CamionService camionService, EntidadBeneficiariaRepository entidadBeneficiariaRepository,
                        DonacionRepository donacionRepository) {
                this.camionService = camionService;
                this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
                this.donacionRepository = donacionRepository;
        }

        @Override
        public void run(String... args) throws Exception {
                if (!camionService.listarTodos().isEmpty()) {
                        System.out.println("Ya existen datos, retornando...");
                        return;
                }
                System.out.println("Cargando datos iniciales de Logística...");

                // Camión 1: Pesado
                camionService.agregarCamion(new CamionRequest(
                                "ABC-123",
                                5000.0,
                                20.0,
                                3.5,
                                "Juan Pérez",
                                "Av. Medrano 951, CABA",
                                -34.5985,
                                -58.4201));

                // Camión 2: Ligero
                camionService.agregarCamion(new CamionRequest(
                                "DEF-456",
                                1500.0,
                                8.0,
                                2.2,
                                "Ana García",
                                "Campus UTN, Mozart 2300, CABA",
                                -34.6593,
                                -58.4682));

                System.out.println("Logística: 2 Camiones cargados correctamente.");

                // --- UBICACIONES COMPARTIDAS ---
                Pais argentina = new Pais("Argentina", "AR");
                Provincia caba = new Provincia("Ciudad Autónoma de Buenos Aires", argentina);
                Provincia pba = new Provincia("Buenos Aires", argentina);

                Ciudad ciudadCaba = new Ciudad("CABA", caba);
                Ciudad banfield = new Ciudad("Banfield", pba);

                // --- ENTIDAD 1: Comedor Los Bajitos ---
                EntidadBeneficiaria comedorLosPibes = new EntidadBeneficiaria();
                comedorLosPibes.setId(1L);
                comedorLosPibes.setRazonSocial("Comedor Los Bajitos");

                // Creamos la dirección (Usando coordenadas cercanas a UTN Medrano)
                Direccion direccionLosPibes = new Direccion("Av. Medrano", 951, ciudadCaba, -34.598414, -58.420215);
                comedorLosPibes.setDireccion(direccionLosPibes);

                comedorLosPibes.agregarContacto(new MedioDeContacto("lospibes@gmail.com", TipoDeContacto.EMAIL));
                comedorLosPibes.agregarContacto(new MedioDeContacto("+5491123456789", TipoDeContacto.WHATSAPP));

                Donacion donacionLeche = new Donacion(
                                101L, 50L, "Leche Larga Vida", 20.0,
                                LocalDate.now().plusMonths(3), 20.5, 0.05, 1L,
                                TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR);

                Donacion donacionFideos = new Donacion(
                                102L, 51L, "Fideos secos", 50.0,
                                LocalDate.now().plusDays(5), 25.0, 0.1, 1L, TipoDeEstadoDonacion.LISTA_PARA_PLANIFICAR);

                comedorLosPibes.agregarDonacionAsignada(donacionLeche);
                comedorLosPibes.agregarDonacionAsignada(donacionFideos);

                // --- ENTIDAD 2: Merendero "Sol Naciente" ---
                EntidadBeneficiaria merenderoSolNaciente = new EntidadBeneficiaria();
                merenderoSolNaciente.setId(2L);
                merenderoSolNaciente.setRazonSocial("Merendero Sol Naciente");

                // Creamos la dirección en Banfield
                Direccion direccionSolNaciente = new Direccion("Maipú", 250, banfield, -34.744410, -58.396112);
                merenderoSolNaciente.setDireccion(direccionSolNaciente);

                merenderoSolNaciente.agregarContacto(new MedioDeContacto("1144445555", TipoDeContacto.SMS));

                Donacion donacionCarne = new Donacion(
                                103L, 52L, "Carne Congelada", 10.0,
                                LocalDate.now().minusDays(2), 10.0, 0.08, 2L, TipoDeEstadoDonacion.PENDIENTE_DE_PESAJE);

                Donacion donacionArroz = new Donacion(
                                104L, 53L, "Arroz Blanco", 100.0,
                                null, 100.0, 0.5, 2L, TipoDeEstadoDonacion.PENDIENTE_DE_PESAJE);

                merenderoSolNaciente.agregarDonacionAsignada(donacionCarne);
                merenderoSolNaciente.agregarDonacionAsignada(donacionArroz);

                entidadBeneficiariaRepository.guardar(comedorLosPibes);
                entidadBeneficiariaRepository.guardar(merenderoSolNaciente);
                donacionRepository.guardar(donacionArroz);
                donacionRepository.guardar(donacionCarne);
                donacionRepository.guardar(donacionFideos);
                donacionRepository.guardar(donacionLeche);
                System.out.println("Entidades beneficiarias generadas");

        }
}
