package ar.edu.utn.frba.dds.donacionesService.main.config;

import ar.edu.utn.frba.dds.donacionesService.main.dtos.donacion.BienRequest;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.donacion.CrearDonacionRequest;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes.HumanoCreateRequest;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes.JuridicoCreateRequest;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes.MedioDeContactoDTO;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.entidadBeneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.entidadBeneficiaria.NecesidadRequest;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.TipoDeContacto;
import ar.edu.utn.frba.dds.donacionesService.main.services.DonacionService;
import ar.edu.utn.frba.dds.donacionesService.main.services.DonanteService;
import ar.edu.utn.frba.dds.donacionesService.main.services.EntidadBeneficiariaService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.cglib.core.Local;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedData(DonanteService donanteService, 
                                    DonacionService donacionService, 
                                    EntidadBeneficiariaService entidadService) {
        return args -> {
            // 1. Cargar Donantes iniciales
            if (donanteService.obtenerTodos().isEmpty()) {
                List<MedioDeContactoDTO> contactosJuan = new ArrayList<>();
                contactosJuan.add(new MedioDeContactoDTO(TipoDeContacto.EMAIL, "juan.perez@example.com"));
                donanteService.agregarDonante(new HumanoCreateRequest("Juan", "Perez", LocalDate.of(1990, 5, 15), "Masculino", "12345678", contactosJuan));

                List<MedioDeContactoDTO> contactosUtn = new ArrayList<>();
                contactosUtn.add(new MedioDeContactoDTO(TipoDeContacto.TELEFONO, "1144556677"));
                donanteService.agregarDonante(new JuridicoCreateRequest("UTN FRBA", "INSTITUCION", "Educación", contactosUtn, new ArrayList<>()));
            }

            // 2. Cargar Entidades y Necesidades (Fideos y Arroz)
            if (entidadService.obtenerTodas().isEmpty()) {
                // Comedor Los Bajitos - Necesita Arroz (Recurrente) y Fideos (Extraordinaria)
                entidadService.crear(new EntidadBeneficiariaRequest("Comedor Los Bajitos", "COMEDOR", "Av. Siempreviva", 742, new ArrayList<>()));
                entidadService.agregarNecesidad(1L, new NecesidadRequest("Arroz", 50.0, "KG", "Necesitamos arroz para el mes.", "RECURRENTE", "P1M"));
                entidadService.agregarNecesidad(1L, new NecesidadRequest("Sillas", 30.0, "UNIDADES", "Necesitamos 30 sillas urgente.", "EXTRAORDINARIA", "P1M"));

                // Fundación Vida - Necesita Ropa (Extraordinaria)
                entidadService.crear(new EntidadBeneficiariaRequest("Fundacion Vida", "ONG", "Calle Falsa", 123, new ArrayList<>()));
                entidadService.agregarNecesidad(2L, new NecesidadRequest("Camperas", 100.0, "UNIDADES", "Abrigos para el invierno.", "EXTRAORDINARIA", "P1M"));
            }

            // 3. Cargar Donaciones en Depósito
            if (donacionService.obtenerTodas().isEmpty()) {
                // Donación 1: Arroz (debería matchear con Comedor Los Bajitos)
                List<BienRequest> bienesArroz = new ArrayList<>();
                bienesArroz.add(new BienRequest("Arroz Blanco", "5kg de arroz", 5.0, "KG", "Arroz", "NUEVO", LocalDate.now().plusMonths(6), null));
                donacionService.crearDonacion(new CrearDonacionRequest(1L, "Donación inicial de alimentos", bienesArroz));

                // Donación 2: Camperas (debería matchear con Fundación Vida)
                List<BienRequest> bienesRopa = new ArrayList<>();
                bienesRopa.add(new BienRequest("Camperas", "Camperas de abrigo", 20.0, "UNIDADES", "Ropa", "USADO", null, null));
                donacionService.crearDonacion(new CrearDonacionRequest(2L, "Ropa de invierno", bienesRopa));
            }

            // 4. FORZAR MATCHMAKING INICIAL
            // Esto es lo que pediste: ejecutar el proceso para que ya haya sugerencias al arrancar
            System.out.println("Ejecutando Matchmaking inicial para precargar sugerencias...");
            donacionService.realizarMatcheoDonaciones();

            System.out.println("Data Seeding completed: Donors, Entities, Donations and SugerenciasMatch added.");
        };
    }
}
