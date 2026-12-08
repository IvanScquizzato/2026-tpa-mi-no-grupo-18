package ar.edu.utn.frba.dds.incentivos.main.config;

import ar.edu.utn.frba.dds.common.config.AppClock;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante.CategoriaDonante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donacion.Donacion;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.MedioDeContacto;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.ProgresoMision;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.RankingDonantes;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.donante.TipoDeContacto;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.Mision;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionCompletitud;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionDonacionesExitosas;
import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.mision.MisionRacha;
import ar.edu.utn.frba.dds.incentivos.main.repositories.CategoriaDonanteRepository;
import ar.edu.utn.frba.dds.incentivos.main.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.incentivos.main.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.incentivos.main.repositories.MisionRepository;
import ar.edu.utn.frba.dds.incentivos.main.repositories.RankingRepository;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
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
            System.out.println("Incentivos: Los datos iniciales ya existen.");
            asegurarRankingInicial();
            asegurarMisionDonanteJuan();
            return;
        }
        System.out.println("Cargando datos iniciales de Incentivos...");

        // 1. Crear insignias para las misiones de la cadena
        Insignia insignia0 = new Insignia("Insignia de Donador Solidario (1 donación exitosa)");
        Insignia insignia1 = new Insignia("Insignia de Donador Novato (1 donación exitosa)");
        Insignia insignia2 = new Insignia("Insignia de Racha Solidaria (3 meses consecutivos)");
        Insignia insignia3 = new Insignia("Insignia de Donador Avanzado (5 donaciones exitosas)");
        Insignia insignia4 = new Insignia("Insignia de Donante Integral (4 categorías distintas)");

        // 2. Crear y persistir categorías
        CategoriaDonante catColaborador = categoriaDonanteRepository.save(
            new CategoriaDonante("COLABORADOR_INICIAL", null, 1));
        CategoriaDonante catSostenedor = categoriaDonanteRepository.save(
            new CategoriaDonante("COLABORADOR_ACTIVO", null, 2));
        CategoriaDonante catTransformador = categoriaDonanteRepository.save(
            new CategoriaDonante("COLABORADOR_LEYENDA", null, 1));

        // 3. Crear y persistir misiones
        Mision mision0 = new Mision("Misión Solidaria: Donación Activa", insignia0, new MisionDonacionesExitosas(1.0));
        Mision mision1 = new Mision("Primera donación exitosa", insignia1, new MisionDonacionesExitosas(1.0));
        Mision mision2 = new Mision("Racha solidaria", insignia2, new MisionRacha(3.0));
        Mision mision3 = new Mision("Donador avanzado", insignia3, new MisionDonacionesExitosas(5.0));
        Mision mision4 = new Mision("Donante integral", insignia4, new MisionCompletitud(4.0));

        mision0.setCategoria(catColaborador);
        mision1.setCategoria(catColaborador);
        mision2.setCategoria(catSostenedor);
        mision3.setCategoria(catSostenedor);
        mision4.setCategoria(catTransformador);

        mision0 = misionRepository.save(mision0);
        mision1 = misionRepository.save(mision1);
        mision2 = misionRepository.save(mision2);
        mision3 = misionRepository.save(mision3);
        mision4 = misionRepository.save(mision4);

        // Enlazar misiones luego de persistirlas
        mision0.setMisionSiguiente(mision1);
        mision1.setMisionAnterior(mision0);
        mision1.setMisionSiguiente(mision2);
        mision2.setMisionAnterior(mision1);
        mision2.setMisionSiguiente(mision3);
        mision3.setMisionAnterior(mision2);
        mision3.setMisionSiguiente(mision4);
        mision4.setMisionAnterior(mision3);

        mision0 = misionRepository.save(mision0);
        mision1 = misionRepository.save(mision1);
        mision2 = misionRepository.save(mision2);
        mision3 = misionRepository.save(mision3);
        mision4 = misionRepository.save(mision4);

        catColaborador.setPrimeraMision(mision0);
        catSostenedor.setPrimeraMision(mision2);
        catTransformador.setPrimeraMision(mision4);
        categoriaDonanteRepository.save(catColaborador);
        categoriaDonanteRepository.save(catSostenedor);
        categoriaDonanteRepository.save(catTransformador);

        // 4. Crear Donantes
        Donante donante1 = new Donante();
        donante1.setIdDonanteDonacionesService(1L);
        donante1.setIdUsuarioAuth(2L);
        donante1.setNombreUsuario("Juan Pérez");
        donante1.setCategoria(catColaborador);
        donante1.setMisionActual(mision0);
        donante1.setFechaInicioMisionActual(AppClock.now().toLocalDate());
        donante1.setMedioContacto(new ArrayList<>(List.of(
            new MedioDeContacto(TipoDeContacto.EMAIL, "juan.perez@test.com"),
            new MedioDeContacto(TipoDeContacto.WHATSAPP, "+5491150599077"),
            new MedioDeContacto(TipoDeContacto.SMS, "+5491150599077")
        )));

        Donante donante2 = new Donante();
        donante2.setIdDonanteDonacionesService(2L);
        donante2.setNombreUsuario("María López");
        donante2.setCategoria(catColaborador);
        donante2.setMisionActual(mision1);
        donante2.setFechaInicioMisionActual(AppClock.now().toLocalDate().minusDays(10));
        donante2.setMedioContacto(new ArrayList<>(List.of(
            new MedioDeContacto(TipoDeContacto.EMAIL, "maria.lopez@test.com")
        )));

        Donante donante3 = new Donante();
        donante3.setIdDonanteDonacionesService(3L);
        donante3.setNombreUsuario("Carlos García");
        donante3.setCategoria(catTransformador);
        donante3.setMisionActual(mision4);
        donante3.setFechaInicioMisionActual(AppClock.now().toLocalDate().minusDays(10));
        donante3.setMedioContacto(new ArrayList<>(List.of(
            new MedioDeContacto(TipoDeContacto.SMS, "+5491166778899")
        )));

        // 4. Crear Donaciones iniciales con IDs de prueba
        Donacion donacion1 = new Donacion(AppClock.now().toLocalDate().minusDays(5), 3.0, "ALIMENTOS", 901L, donante1, "Catedral");
        donacion1.setFueRecibida(true);
        donacion1.setFechaDeRecepcion(AppClock.now().toLocalDate().minusDays(5));

        Donacion donacion2 = new Donacion(AppClock.now().toLocalDate().minusDays(2), 2.0, "ROPA", 902L, donante1, null);
        donacion2.setFueRecibida(false);

        Donacion donacion3 = new Donacion(AppClock.now().toLocalDate().minusDays(12), 10.0, "ALIMENTOS", 903L, donante2, "Hogar de Dia");
        donacion3.setFueRecibida(true);
        donacion3.setFechaDeRecepcion(AppClock.now().toLocalDate().minusDays(12));

        Donacion donacion4 = new Donacion(AppClock.now().toLocalDate().minusDays(15), 25.0, "ROPA", 904L, donante3, "Catedral");
        donacion4.setFueRecibida(true);
        donacion4.setFechaDeRecepcion(AppClock.now().toLocalDate().minusDays(15));

        // Asociar donaciones a donantes
        donante1.registrarDonacion(donacion1);
        donante1.registrarDonacion(donacion2);
        donante2.registrarDonacion(donacion3);
        donante3.registrarDonacion(donacion4);

        // Guardar en repositorios
        donante1 = donanteRepository.save(donante1);
        donante2 = donanteRepository.save(donante2);
        donante3 = donanteRepository.save(donante3);

        // Calcular progreso inicial
        donante1.setProgresoMisionActual(mision0.calcularProgreso(donante1));
        donante2.setProgresoMisionActual(mision1.calcularProgreso(donante2));
        donante3.setProgresoMisionActual(mision4.calcularProgreso(donante3));

        donante1 = donanteRepository.save(donante1);
        donante2 = donanteRepository.save(donante2);
        donante3 = donanteRepository.save(donante3);

        // 5. Crear y guardar el ranking del período
        RankingDonantes ranking = new RankingDonantes(AppClock.now().toLocalDate(), List.of(donante1, donante2, donante3));
        rankingRepository.save(ranking);

        RankingDonantes rankingAnterior = new RankingDonantes(
                YearMonth.from(AppClock.now()).minusMonths(1).atDay(1),
                List.of(donante1, donante2, donante3));
        rankingRepository.save(rankingAnterior);

        System.out.println("Incentivos: Datos iniciales cargados correctamente (3 Donantes, 4 Donaciones, Rankings y Misiones).");
    }

    private void asegurarMisionDonanteJuan() {
        try {
            Optional<Donante> donanteOpt = donanteRepository.findByIdDonanteDonacionesService(1L)
                .or(() -> donanteRepository.findById(1L));
            if (donanteOpt.isPresent()) {
                Donante donante = donanteOpt.get();

                // Asegurar contactos actualizados (+5491150599077)
                if (donante.getMedioContacto() == null) {
                    donante.setMedioContacto(new ArrayList<>());
                }
                boolean hasWhatsapp = donante.getMedioContacto().stream()
                    .anyMatch(c -> c.getTipo() == TipoDeContacto.WHATSAPP);
                boolean hasSms = donante.getMedioContacto().stream()
                    .anyMatch(c -> c.getTipo() == TipoDeContacto.SMS);
                for (MedioDeContacto mc : donante.getMedioContacto()) {
                    if (mc.getTipo() == TipoDeContacto.WHATSAPP || mc.getTipo() == TipoDeContacto.SMS) {
                        mc.setValor("+5491150599077");
                    }
                }
                if (!hasWhatsapp) {
                    donante.getMedioContacto().add(new MedioDeContacto(TipoDeContacto.WHATSAPP, "+5491150599077"));
                }
                if (!hasSms) {
                    donante.getMedioContacto().add(new MedioDeContacto(TipoDeContacto.SMS, "+5491150599077"));
                }

                String nombreMisionNueva = "Misión Solidaria: Donación Activa";
                boolean yaTieneMision = donante.getMisionActual() != null 
                    && nombreMisionNueva.equals(donante.getMisionActual().getNombre());

                if (!yaTieneMision) {
                    System.out.println("Incentivos: Asignando nueva misión '" + nombreMisionNueva + "' a " + donante.getNombreUsuario());
                    Insignia insignia = new Insignia("Insignia de Donador Solidario (1 donación exitosa)");
                    Mision nuevaMision = new Mision(nombreMisionNueva, insignia, new MisionDonacionesExitosas(1.0));
                    
                    CategoriaDonante cat = donante.getCategoria();
                    if (cat == null) {
                        cat = categoriaDonanteRepository.findAll().stream().findFirst().orElse(null);
                        donante.setCategoria(cat);
                    }
                    nuevaMision.setCategoria(cat);

                    if (donante.getMisionActual() != null) {
                        nuevaMision.setMisionSiguiente(donante.getMisionActual());
                    }
                    nuevaMision = misionRepository.save(nuevaMision);
                    donante.setMisionActual(nuevaMision);
                    donante.setFechaInicioMisionActual(AppClock.now().toLocalDate());
                    donante.setProgresoMisionActual(new ProgresoMision(0.0, 0.0, 1.0));
                    donanteRepository.save(donante);
                    System.out.println("Incentivos: Nueva misión asignada con éxito a " + donante.getNombreUsuario());
                } else {
                    donanteRepository.save(donante);
                }
            }
        } catch (Exception e) {
            System.err.println("Incentivos: Advertencia al asegurar misión de Juan: " + e.getMessage());
        }
    }

    private void asegurarRankingInicial() {
        try {
            List<RankingDonantes> conDatos = rankingRepository.findConDatos(PageRequest.of(0, 1));
            if (conDatos.isEmpty()) {
                System.out.println("Incentivos: No se encontro ranking con datos persistido. Asegurando ranking...");
                List<Donante> donantes = donanteRepository.findAll();
                YearMonth periodoActual = YearMonth.from(AppClock.now());

                List<RankingDonantes> existActual = rankingRepository.findByAnioAndMes(periodoActual.getYear(), periodoActual.getMonthValue());
                existActual.forEach(rankingRepository::delete);

                RankingDonantes rActual = new RankingDonantes(periodoActual.atDay(1), donantes);
                rankingRepository.save(rActual);

                List<RankingDonantes> existAnt = rankingRepository.findByAnioAndMes(periodoActual.minusMonths(1).getYear(), periodoActual.minusMonths(1).getMonthValue());
                existAnt.forEach(rankingRepository::delete);

                RankingDonantes rAnterior = new RankingDonantes(periodoActual.minusMonths(1).atDay(1), donantes);
                rankingRepository.save(rAnterior);
                System.out.println("Incentivos: Ranking inicial asegurado para " + periodoActual + " y " + periodoActual.minusMonths(1) + " con " + rActual.getRanking().size() + " donantes.");
            } else {
                System.out.println("Incentivos: Ranking ya existe en base de datos con datos persistidos.");
            }
        } catch (Exception e) {
            System.err.println("Incentivos: Advertencia al asegurar ranking inicial: " + e.getMessage());
        }
    }
}
