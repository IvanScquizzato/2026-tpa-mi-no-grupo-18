import java.nio.file.*;
public class Edit {
    public static void main(String[] args) throws Exception {
        Path p = Paths.get("G:/Mi unidad/.UTN/DDSI/Java-projects/TP/2026-tpa-mi-no-grupo-18-1/front-end-app/src/main/java/ar/edu/utn/frba/dds/front_end_app/controllers/PersonaAdministradoraController.java");
        String c = new String(Files.readAllBytes(p), "UTF-8");
        
        if (!c.contains("import org.springframework.web.bind.annotation.PostMapping;")) {
            c = c.replace("import org.springframework.web.bind.annotation.GetMapping;", "import org.springframework.web.bind.annotation.GetMapping;\nimport org.springframework.web.bind.annotation.PostMapping;\nimport org.springframework.web.bind.annotation.PathVariable;");
        }
        
        String newMethods = "\n  @PostMapping(\"/donantes/{id}/baja\")\n  public String bajaDonante(@PathVariable(\"id\") Long id) {\n      donanteApiService.darDeBajaDonante(id);\n      return \"redirect:/personaAdministradora/gestionDeDonantes\";\n  }\n\n  @PostMapping(\"/donantes/{id}/alta\")\n  public String altaDonante(@PathVariable(\"id\") Long id) {\n      donanteApiService.darDeAltaDonante(id);\n      return \"redirect:/personaAdministradora/gestionDeDonantes\";\n  }\n}\n";
        c = c.substring(0, c.lastIndexOf("}")) + newMethods;
        Files.write(p, c.getBytes("UTF-8"));
    }
}