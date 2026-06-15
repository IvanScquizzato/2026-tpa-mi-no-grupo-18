package ar.edu.utn.frba.dds.logisticaService.main.config;

import ar.edu.utn.frba.dds.logisticaService.main.dtos.camion.CamionRequest;
import ar.edu.utn.frba.dds.logisticaService.main.services.CamionService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CamionService camionService;

    public DataInitializer(CamionService camionService) {
        this.camionService = camionService;
    }

    @Override
    public void run(String... args) throws Exception {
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
                -58.4201
        ));

        // Camión 2: Ligero
        camionService.agregarCamion(new CamionRequest(
                "DEF-456", 
                1500.0, 
                8.0, 
                2.2, 
                "Ana García", 
                "Campus UTN, Mozart 2300, CABA", 
                -34.6593, 
                -58.4682
        ));

        System.out.println("Logística: 2 Camiones cargados correctamente.");
    }
}
