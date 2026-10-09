import java.nio.file.*;
public class EditHtml {
    public static void main(String[] args) throws Exception {
        Path p = Paths.get("G:/Mi unidad/.UTN/DDSI/Java-projects/TP/2026-tpa-mi-no-grupo-18-1/front-end-app/src/main/resources/templates/personaAdministradora/gestionDeDonantes.html");
        String c = new String(Files.readAllBytes(p), "UTF-8");
        
        // Update Estado
        c = c.replace("<td><span class=\"etiquetaEstado\">N/A</span></td>", "<td><span class=\"etiquetaEstado\" th:text=\" ? 'Activo' : 'Dado de baja'\" th:style=\" ? 'color: #28a745; background-color: #e8f5e9;' : 'color: #dc3545; background-color: #f8d7da;'\"></span></td>");
        
        // Update Action Buttons
        String oldBajaButton = "<a href=\"#modalBajaDonante\" class=\"botonAccionTabla botonPeligro\" title=\"Dar de baja\">\n                  <i class=\"fas fa-user-slash\" aria-hidden=\"true\"></i>\n                </a>";
        String newButtons = "<a th:href=\"'#modalBajaDonante-' + \" class=\"botonAccionTabla botonPeligro\" title=\"Dar de baja\" th:if=\"\">\n                  <i class=\"fas fa-user-slash\" aria-hidden=\"true\"></i>\n                </a>\n                <a th:href=\"'#modalAltaDonante-' + \" class=\"botonAccionTabla\" style=\"color: #28a745; border-color: #28a745;\" title=\"Dar de alta\" th:unless=\"\">\n                  <i class=\"fas fa-user-check\" aria-hidden=\"true\"></i>\n                </a>";
        c = c.replace(oldBajaButton, newButtons);
        
        // The tricky part: moving the modals inside the loop. 
        // It's probably easier to just add the modal HTML inside the loop, and remove the bottom ones, OR 
        // simply append the modals right after the </tr> and remove the hardcoded ones at the bottom.
        // Wait, if I append it after </tr>, it's inside <tbody> but not in <tr>, which is invalid HTML (modals should be outside table).
        // But with CSS :target, it doesn't matter much where it is.
        // Let's use JS instead! It's MUCH safer and cleaner.
        
        Files.write(p, c.getBytes("UTF-8"));
    }
}