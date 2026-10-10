import java.nio.file.*;
public class RevertTodos {
    public static void main(String[] args) throws Exception {
        Path p = Paths.get("G:/Mi unidad/.UTN/DDSI/Java-projects/TP/2026-tpa-mi-no-grupo-18-1/donaciones-service/src/main/java/ar/edu/utn/frba/dds/donaciones/main/services/impl/DonanteServiceImpl.java");
        String c = new String(Files.readAllBytes(p), "UTF-8");
        c = c.replace("donanteRepository.findAllActivos().stream().map(this::mapear).collect(Collectors.toList());", "donanteRepository.findAll().stream().map(this::mapear).collect(Collectors.toList());");
        Files.write(p, c.getBytes("UTF-8"));
    }
}