import java.nio.file.*;
public class FixBackend {
    public static void main(String[] args) throws Exception {
        // 1. DonanteService
        Path ps = Paths.get("G:/Mi unidad/.UTN/DDSI/Java-projects/TP/2026-tpa-mi-no-grupo-18-1/donaciones-service/src/main/java/ar/edu/utn/frba/dds/donaciones/main/services/DonanteService.java");
        String cs = new String(Files.readAllBytes(ps), "UTF-8");
        cs = cs.replace("public List<DonanteResponse> obtenerTodos();", "public List<DonanteResponse> obtenerTodos();\n  public List<DonanteResponse> obtenerTodosIncluyendoInactivos();");
        Files.write(ps, cs.getBytes("UTF-8"));

        // 2. DonanteServiceImpl
        Path psi = Paths.get("G:/Mi unidad/.UTN/DDSI/Java-projects/TP/2026-tpa-mi-no-grupo-18-1/donaciones-service/src/main/java/ar/edu/utn/frba/dds/donaciones/main/services/impl/DonanteServiceImpl.java");
        String csi = new String(Files.readAllBytes(psi), "UTF-8");
        csi = csi.replace("return donanteRepository.findAll().stream().map(this::mapear).collect(Collectors.toList());", "return donanteRepository.findAllActivos().stream().map(this::mapear).collect(Collectors.toList());");
        
        String newImpl = "\n    public List<DonanteResponse> obtenerTodosIncluyendoInactivos() {\n        return donanteRepository.findAll().stream().map(this::mapear).collect(Collectors.toList());\n    }\n";
        csi = csi.replace("public List<DonanteResponse> obtenerTodos() {\n        return donanteRepository.findAllActivos().stream().map(this::mapear).collect(Collectors.toList());\n    }", "public List<DonanteResponse> obtenerTodos() {\n        return donanteRepository.findAllActivos().stream().map(this::mapear).collect(Collectors.toList());\n    }" + newImpl);
        Files.write(psi, csi.getBytes("UTF-8"));

        // 3. DonanteController
        Path pc = Paths.get("G:/Mi unidad/.UTN/DDSI/Java-projects/TP/2026-tpa-mi-no-grupo-18-1/donaciones-service/src/main/java/ar/edu/utn/frba/dds/donaciones/main/controllers/DonanteController.java");
        String cc = new String(Files.readAllBytes(pc), "UTF-8");
        String newController = "\n  @GetMapping(\"/todos\")\n  public List<DonanteResponse> obtenerTodosIncluyendoInactivos(){\n    return this.donanteService.obtenerTodosIncluyendoInactivos();\n  }\n";
        cc = cc.replace("return this.donanteService.obtenerTodos();\n  }", "return this.donanteService.obtenerTodos();\n  }" + newController);
        Files.write(pc, cc.getBytes("UTF-8"));
    }
}