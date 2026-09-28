package ar.edu.utn.frba.dds.incentivos.main.config;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaDonante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.*;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.Mision;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionDonacionesExitosas;
import ar.edu.utn.frba.dds.incentivos.main.repositories.CategoriaDonanteRepository;
import ar.edu.utn.frba.dds.incentivos.main.repositories.MisionRepository;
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
    private final MisionRepository misionRepository;
    private final CategoriaDonanteRepository categoriaDonanteRepository;

    public DataInitializer(DonanteRepository donanteRepository,
                           DonacionRepository donacionRepository,
                           RankingRepository rankingRepository,
                           MisionRepository misionRepository,
                           CategoriaDonanteRepository categoriaDonanteRepository) {
        this.donanteRepository = donanteRepository;
        this.donacionRepository = donacionRepository;
        this.rankingRepository = rankingRepository;
        this.misionRepository = misionRepository;
        this.categoriaDonanteRepository = categoriaDonanteRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (donanteRepository.count() > 0 || categoriaDonanteRepository.count() > 0) {
            System.out.println("Incentivos: Los datos iniciales ya existen. Omitiendo seed.");
            return;
        }
        System.out.println("Cargando datos iniciales de Incentivos...");

        // 1. Crear insignias
        Insignia insignia1 = new Insignia("Insignia de Donador Novato (1 donación exitosa)");
        Insignia insignia2 = new Insignia("Insignia de Donador Avanzado (5 donaciones exitosas)");

        // 2. Crear y persistir categorías
        CategoriaDonante catActivo = categoriaDonanteRepository.save(new CategoriaDonante("COLABORADOR_ACTIVO", null, 2));
        CategoriaDonante catInicial = categoriaDonanteRepository.save(new CategoriaDonante("COLABORADOR_INICIAL", null, 1));
        CategoriaDonante catLeyenda = categoriaDonanteRepository.save(new CategoriaDonante("COLABORADOR_LEYENDA", null, 3));

        // 3. Crear y persistir misiones
        Mision mision1 = new Mision("Mision donaciones exitosas 1", insignia1, new MisionDonacionesExitosas(1.0));
        Mision mision2 = new Mision("Mision donaciones exitosas 2", insignia2, new MisionDonacionesExitosas(5.0));

        mision1.setCategoria(catActivo);
        mision2.setCategoria(catActivo);

        mision1 = misionRepository.save(mision1);
        mision2 = misionRepository.save(mision2);

        // Enlazar misiones luego de persistirlas
        mision1.setMisionSiguiente(mision2);
        mision2.setMisionAnterior(mision1);

        mision1 = misionRepository.save(mision1);
        mision2 = misionRepository.save(mision2);

        catActivo.setPrimeraMision(mision1);
        categoriaDonanteRepository.save(catActivo);

        // 4. Crear Donantes iniciales (alineados con donaciones-service)
        Donante donante1 = new Donante();
        donante1.setId(1L);
        donante1.setNombreUsuario("Juan Perez");
        donante1.setCategoria(catActivo);
        donante1.setMisionActual(mision1);
        donante1.setFechaInicioMisionActual(LocalDate.now().minusDays(10));
        donante1.setMedioContacto(new ArrayList<>(List.of(
            new MedioDeContacto(TipoDeContacto.EMAIL, "juan.perez@example.com")
        )));

        Donante donante2 = new Donante();
        donante2.setId(2L);
        donante2.setNombreUsuario("UTN FRBA");
        donante2.setCategoria(catInicial);
        donante2.setMisionActual(mision1);
        donante2.setFechaInicioMisionActual(LocalDate.now().minusDays(10));
        donante2.setMedioContacto(new ArrayList<>(List.of(
            new MedioDeContacto(TipoDeContacto.SMS, "1144556677")
        )));
 
        Donante donante3 = new Donante();
        donante3.setId(3L);
        donante3.setNombreUsuario("Facundo Test");
        donante3.setCategoria(catLeyenda);
        donante3.setMisionActual(mision1);
        donante3.setFechaInicioMisionActual(LocalDate.now().minusDays(10));
        donante3.setMedioContacto(new ArrayList<>(List.of(
            new MedioDeContacto(TipoDeContacto.SMS, "5491139393202"),
            new MedioDeContacto(TipoDeContacto.WHATSAPP, "5491139393202")
        )));
 
        // 4. Crear Donaciones iniciales con IDs de prueba
        Donacion donacion1 = new Donacion(LocalDate.now().minusDays(5), 3.0, "ALIMENTOS", 901L, donante1, "Catedral");
        donacion1.setFueRecibida(true);
        donacion1.setFechaDeRecepcion(LocalDate.now().minusDays(5));

        Donacion donacion2 = new Donacion(LocalDate.now().minusDays(2), 2.0, "ROPA", 902L, donante1, null);
        donacion2.setFueRecibida(false);
        
        Donacion donacion3 = new Donacion(LocalDate.now().minusDays(12), 10.0, "ALIMENTOS", 903L, donante2, "Hogar de Dia");
        donacion3.setFueRecibida(true);
        donacion3.setFechaDeRecepcion(LocalDate.now().minusDays(12));

        Donacion donacion4 = new Donacion(LocalDate.now().minusDays(15), 25.0, "ROPA", 904L, donante3, "Catedral");
        donacion4.setFueRecibida(true);
        donacion4.setFechaDeRecepcion(LocalDate.now().minusDays(15));

        // Guardar donantes iniciales
        donante1 = donanteRepository.save(donante1);
        donante2 = donanteRepository.save(donante2);
        donante3 = donanteRepository.save(donante3);

        // Guardar donaciones en su propio repositorio (al quitarse cascade=ALL de Donante)
        donacion1 = donacionRepository.save(donacion1);
        donacion2 = donacionRepository.save(donacion2);
        donacion3 = donacionRepository.save(donacion3);
        donacion4 = donacionRepository.save(donacion4);

        // Asociar donaciones a donantes
        donante1.registrarDonacion(donacion1);
        donante1.registrarDonacion(donacion2);
        donante2.registrarDonacion(donacion3);
        donante3.registrarDonacion(donacion4);

        // Calcular progreso inicial
        donante1.setProgresoMisionActual(mision1.calcularProgreso(donante1));
        donante2.setProgresoMisionActual(mision1.calcularProgreso(donante2));
        donante3.setProgresoMisionActual(mision1.calcularProgreso(donante3));
        
        donante1 = donanteRepository.save(donante1);
        donante2 = donanteRepository.save(donante2);
        donante3 = donanteRepository.save(donante3);

        // 5. Crear y guardar Ranking
        RankingDonantes ranking = new RankingDonantes();
        ranking.setRanking(List.of(new DonanteEnRanking(donante3, 1), new DonanteEnRanking(donante2, 2), new DonanteEnRanking(donante1, 3))); // 3 es 1ero, 2 es 2do, 1 es 3ero
        ranking.setFechaRanking(LocalDate.now());
        rankingRepository.save(ranking);

        System.out.println("Incentivos: Datos iniciales cargados correctamente (3 Donantes, 4 Donaciones, 1 Ranking y Misiones).");
    }
}
