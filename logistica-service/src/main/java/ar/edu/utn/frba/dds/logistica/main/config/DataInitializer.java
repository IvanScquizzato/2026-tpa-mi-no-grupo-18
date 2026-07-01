package ar.edu.utn.frba.dds.logistica.main.config;

import ar.edu.utn.frba.dds.logistica.main.dtos.camion.CamionRequest;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.MedioDeContacto;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.actores.TipoDeContacto;
import ar.edu.utn.frba.dds.logistica.main.modelsEntities.donaciones.Donacion;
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
    public DataInitializer(CamionService camionService, EntidadBeneficiariaRepository entidadBeneficiariaRepository, DonacionRepository donacionRepository) {
        this.camionService = camionService;
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
        this.donacionRepository = donacionRepository;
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

        System.out.println("Logística: 1 Camión cargado correctamente.");

        // --- UBICACIONES COMPARTIDAS ---
        Pais argentina = new Pais("Argentina", "AR");
        Provincia caba = new Provincia("Ciudad Autónoma de Buenos Aires", argentina);
        Ciudad ciudadCaba = new Ciudad("CABA", caba);

        // --- ENTIDAD 1: Comedor "Los Pibes" ---
        EntidadBeneficiaria comedorLosPibes = new EntidadBeneficiaria();
        comedorLosPibes.setId(1L);
        comedorLosPibes.setRazonSocial("Comedor Los Pibes");

        // Creamos la dirección (Usando coordenadas cercanas a UTN Medrano)
        Direccion direccionLosPibes = new Direccion("Av. Medrano", 951, ciudadCaba, -34.598414, -58.420215);
        comedorLosPibes.setDireccion(direccionLosPibes);

        comedorLosPibes.agregarContacto(new MedioDeContacto("lospibes@gmail.com", TipoDeContacto.EMAIL));
        comedorLosPibes.agregarContacto(new MedioDeContacto("+5491123456789", TipoDeContacto.WHATSAPP));

        Donacion donacionLeche = new Donacion(
                101L, 50L, "Leche Larga Vida", 20.0,
                LocalDate.now().plusMonths(3), 20.5, 0.05, 1L, false, true
        );

        comedorLosPibes.agregarDonacionAsignada(donacionLeche);

        entidadBeneficiariaRepository.guardar(comedorLosPibes);
        donacionRepository.guardar(donacionLeche);
        
        System.out.println("Entidades beneficiarias generadas");

    }
}

