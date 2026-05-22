package ar.edu.utn.frba.dds.donacionesService.main.config;

import ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes.HumanoCreateRequest;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes.JuridicoCreateRequest;
import ar.edu.utn.frba.dds.donacionesService.main.dtos.donantes.MedioDeContactoDTO;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.TipoDeContacto;
import ar.edu.utn.frba.dds.donacionesService.main.services.DonanteService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedData(DonanteService donanteService) {
        return args -> {
            // Seed a Human Donor
            if (donanteService.obtenerTodos().isEmpty()) {
                List<MedioDeContactoDTO> contactosHumana = new ArrayList<>();
                contactosHumana.add(new MedioDeContactoDTO(TipoDeContacto.EMAIL, "juan.perez@example.com"));
                
                HumanoCreateRequest juan = new HumanoCreateRequest(
                    "Juan",
                    "Perez",
                    LocalDate.of(1990, 5, 15),
                    "Masculino",
                    "12345678",
                    contactosHumana
                );
                donanteService.agregarDonante(juan);

                // Seed a Legal Entity Donor
                List<MedioDeContactoDTO> contactosJuridica = new ArrayList<>();
                contactosJuridica.add(new MedioDeContactoDTO(TipoDeContacto.TELEFONO, "1144556677"));
                
                JuridicoCreateRequest utn = new JuridicoCreateRequest(
                    "UTN FRBA",
                    "INSTITUCION",
                    "Educación",
                    contactosJuridica,
                    new ArrayList<>() // Sin representantes iniciales
                );
                donanteService.agregarDonante(utn);
                
                System.out.println("Data Seeding completed: Initial donors added.");
            }
        };
    }
}
