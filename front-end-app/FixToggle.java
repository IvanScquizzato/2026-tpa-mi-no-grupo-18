import java.nio.file.*;
public class FixToggle {
    public static void main(String[] args) throws Exception {
        Path p = Paths.get("G:/Mi unidad/.UTN/DDSI/Java-projects/TP/2026-tpa-mi-no-grupo-18-1/front-end-app/src/main/resources/templates/personaAdministradora/gestionDeDonantes.html");
        String c = new String(Files.readAllBytes(p), "UTF-8");
        
        // 1. Add th:classappend to <tr>
        c = c.replace("<tr th:each=\"donante : ${donantes}\">", "<tr th:each=\"donante : ${donantes}\" th:classappend=\"${donante.estaActivo != null and donante.estaActivo} ? '' : 'filaInactiva'\">");
        
        // 2. Add the CSS block to hide inactive rows
        String css = "<style>\n" +
        "  /* Pure CSS toggle logic without JS */\n" +
        "  .barraHerramientasDonantes:has(#mostrarInactivos:not(:checked)) ~ .tarjetaTabla .filaInactiva {\n" +
        "      display: none;\n" +
        "  }\n" +
        "</style>\n";
        
        c = c.replace("</th:block>\n</html>", "</th:block>\n" + css + "</html>");
        
        Files.write(p, c.getBytes("UTF-8"));
    }
}