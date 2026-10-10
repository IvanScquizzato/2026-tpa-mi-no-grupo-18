import java.nio.file.*;
public class FixHtml {
    public static void main(String[] args) throws Exception {
        Path p = Paths.get("G:/Mi unidad/.UTN/DDSI/Java-projects/TP/2026-tpa-mi-no-grupo-18-1/front-end-app/src/main/resources/templates/personaAdministradora/gestionDeDonantes.html");
        String c = new String(Files.readAllBytes(p), "UTF-8");
        
        c = c.replace("th:text=\" ? 'Activo' : 'Dado de baja'\"", "th:text=\"${donante.estaActivo != null and donante.estaActivo} ? 'Activo' : 'Dado de baja'\"");
        c = c.replace("th:style=\" ? 'color: #28a745; background-color: #e8f5e9;' : 'color: #dc3545; background-color: #f8d7da;'\"", "th:style=\"${donante.estaActivo != null and donante.estaActivo} ? 'color: #28a745; background-color: #e8f5e9;' : 'color: #dc3545; background-color: #f8d7da;'\"");
        c = c.replace("data-th-data-id=\"\"", "data-th-data-id=\"${donante.id}\"");
        c = c.replace("data-th-data-nombre=\"\"", "data-th-data-nombre=\"${donante.nombre}\"");
        c = c.replace("th:if=\"\"", "th:if=\"${donante.estaActivo == null or donante.estaActivo}\"");
        c = c.replace("th:unless=\"\"", "th:unless=\"${donante.estaActivo == null or donante.estaActivo}\"");

        Files.write(p, c.getBytes("UTF-8"));
    }
}