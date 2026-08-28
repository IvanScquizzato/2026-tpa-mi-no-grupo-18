package ar.edu.utn.frba.dds.incentivos.main.config;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaDonante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.*;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.Mision;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionDonacionesExitosas;
import ar.edu.utn.frba.dds.incentivos.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.incentivos.main.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.incentivos.main.repositories.RankingRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    private final DonanteRepository donanteRepository;
    private final DonacionRepository donacionRepository;
    private final RankingRepository rankingRepository;

    public DataInitializer(DonanteRepository donanteRepository,
                           DonacionRepository donacionRepository,
                           RankingRepository rankingRepository) {
        this.donanteRepository = donanteRepository;
        this.donacionRepository = donacionRepository;
        this.rankingRepository = rankingRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Cargando datos iniciales de Incentivos...");

        // 1. Crear insignias
        Insignia insignia1 = new Insignia("Insignia de Donador Novato (1 donación exitosa)");
        Insignia insignia2 = new Insignia("Insignia de Donador Avanzado (5 donaciones exitosas)");

        // 2. Crear misiones
        Mision mision1 = new Mision("Mision donaciones exitosas 1", insignia1, new MisionDonacionesExitosas(1.0));
        Mision mision2 = new Mision("Mision donaciones exitosas 2", insignia2, new MisionDonacionesExitosas(5.0));

        mision1.setMisionSiguiente(mision2);
        mision2.setMisionAnterior(mision1);

        CategoriaDonante catActivo = new CategoriaDonante("COLABORADOR_ACTIVO", null, 2);
        mision1.setCategoria(catActivo);
        mision2.setCategoria(catActivo);

        // 3. Crear Donantes
        Donante donante1 = new Donante();
        donante1.setId(1L);
        donante1.setCategoria(new CategoriaDonante("COLABORADOR_ACTIVO", null, 2));
        donante1.setMisionActual(mision1);
        donante1.setFechaInicioMisionActual(LocalDate.now().minusDays(10));
        donante1.setMedioContacto(new ArrayList<>(List.of(
            new MedioDeContacto(TipoDeContacto.EMAIL, "dante@test.com"),
            new MedioDeContacto(TipoDeContacto.WHATSAPP, "+5491122334455")
        )));

        Donante donante2 = new Donante();
        donante2.setId(2L);
        donante2.setCategoria(new CategoriaDonante("COLABORADOR_INICIAL", null, 1));
        donante2.setMisionActual(mision1);
        donante2.setFechaInicioMisionActual(LocalDate.now().minusDays(10));
        donante2.setMedioContacto(new ArrayList<>(List.of(
            new MedioDeContacto(TipoDeContacto.EMAIL, "facundo@test.com")
        )));
 
        Donante donante3 = new Donante();
        donante3.setId(3L);
        donante3.setCategoria(new CategoriaDonante("COLABORADOR_LEYENDA", null, 3));
        donante3.setMisionActual(mision1);
        donante3.setFechaInicioMisionActual(LocalDate.now().minusDays(10));
        donante3.setMedioContacto(new ArrayList<>(List.of(
            new MedioDeContacto(TipoDeContacto.SMS, "+5491166778899")
        )));
 
        // 4. Crear Donaciones
        Donacion donacion1 = new Donacion(1L, LocalDate.now().minusDays(5), 3.0, "ALIMENTOS", LocalDate.now().minusDays(5), 101L, true, "Catedral");
        Donacion donacion2 = new Donacion(2L, LocalDate.now().minusDays(2), 2.0, "ROPA", null, 102L, false, null);
        
        Donacion donacion3 = new Donacion(3L, LocalDate.now().minusDays(12), 10.0, "ALIMENTOS", LocalDate.now().minusDays(12), 201L, true, "Hogar de Dia");
        Donacion donacion4 = new Donacion(4L, LocalDate.now().minusDays(15), 25.0, "ROPA", LocalDate.now().minusDays(15), 301L,  true, "Catedral");
 
        // Asociar donaciones a donantes
        donante1.registrarDonacion(donacion1);
        donante1.registrarDonacion(donacion2);
        donante2.registrarDonacion(donacion3);
        donante3.registrarDonacion(donacion4);
 
        // Guardar en repositorios
        donanteRepository.save(donante1);
        donanteRepository.save(donante2);
        donanteRepository.save(donante3);
 
        donacionRepository.save(donacion1);
        donacionRepository.save(donacion2);
        donacionRepository.save(donacion3);
        donacionRepository.save(donacion4);
 
        // Calcular progreso inicial
        donante1.setProgresoMisionActual(mision1.calcularProgreso(donante1));
        donante2.setProgresoMisionActual(mision1.calcularProgreso(donante2));
        donante3.setProgresoMisionActual(mision1.calcularProgreso(donante3));
        
        donanteRepository.save(donante1);
        donanteRepository.save(donante2);
        donanteRepository.save(donante3);

        // 5. Crear y guardar Ranking
        RankingDonantes ranking = new RankingDonantes();
        ranking.setRanking(List.of(new DonanteEnRanking(donante3, 1), new DonanteEnRanking(donante2, 2), new DonanteEnRanking(donante1, 3))); // 3 es 1ero, 2 es 2do, 1 es 3ero);
        ranking.setFechaRanking(LocalDate.now());
        rankingRepository.save(ranking);

        System.out.println("Incentivos: Datos iniciales cargados correctamente (3 Donantes, 4 Donaciones, 1 Ranking y Misiones).");
    }
}
