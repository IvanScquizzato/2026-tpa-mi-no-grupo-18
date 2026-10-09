import java.nio.file.*;
public class InjectNoJs {
    public static void main(String[] args) throws Exception {
        Path p = Paths.get("G:/Mi unidad/.UTN/DDSI/Java-projects/TP/2026-tpa-mi-no-grupo-18-1/front-end-app/src/main/resources/templates/personaAdministradora/gestionDeDonantes.html");
        String c = new String(Files.readAllBytes(p), "UTF-8");
        
        // 1. Remove bottom script
        int scriptIndex = c.indexOf("<script>");
        if(scriptIndex != -1) {
            c = c.substring(0, scriptIndex) + "</html>";
        }
        
        // 2. Remove bottom modales (Modal 2: BAJA and Modal ALTA)
        // Find the start of Modal 2
        int m2Index = c.indexOf("<!-- ======================================================================\n       MODAL 2: BAJA");
        int m3Index = c.indexOf("<!-- ======================================================================\n       MODAL 3: REPRESENTANTES");
        if (m2Index != -1 && m3Index != -1) {
            c = c.substring(0, m2Index) + c.substring(m3Index);
        }
        
        // 3. Replace buttons in td.celdaAcciones
        String oldBtnBaja = "<a href=\"#modalBajaDonante\" data-th-data-id=\"${donante.id}\" data-th-data-nombre=\"${donante.nombre}\" class=\"botonAccionTabla botonPeligro\" title=\"Dar de baja\" th:if=\"${donante.estaActivo == null or donante.estaActivo}\">\n                  <i class=\"fas fa-user-slash\" aria-hidden=\"true\"></i>\n                </a>";
        String oldBtnAlta = "<a href=\"#modalAltaDonante\" data-th-data-id=\"${donante.id}\" data-th-data-nombre=\"${donante.nombre}\" class=\"botonAccionTabla\" style=\"color: #28a745; border-color: #28a745;\" title=\"Dar de alta\" th:unless=\"${donante.estaActivo == null or donante.estaActivo}\">\n                  <i class=\"fas fa-user-check\" aria-hidden=\"true\"></i>\n                </a>";
        
        String newBtnBaja = "<a th:href=\"'#modalBajaDonante-' + ${donante.id}\" class=\"botonAccionTabla botonPeligro\" title=\"Dar de baja\" th:if=\"${donante.estaActivo == null or donante.estaActivo}\">\n                  <i class=\"fas fa-user-slash\" aria-hidden=\"true\"></i>\n                </a>";
        String newBtnAlta = "<a th:href=\"'#modalAltaDonante-' + ${donante.id}\" class=\"botonAccionTabla\" style=\"color: #28a745; border-color: #28a745;\" title=\"Dar de alta\" th:unless=\"${donante.estaActivo == null or donante.estaActivo}\">\n                  <i class=\"fas fa-user-check\" aria-hidden=\"true\"></i>\n                </a>";
        
        c = c.replace(oldBtnBaja, newBtnBaja);
        c = c.replace(oldBtnAlta, newBtnAlta);
        
        // 4. Inject Modales into celdaAcciones
        String newModales = "\n<!-- Modales de Baja y Alta (Generados por fila) -->\n" +
"<div class=\"capaModal\" th:id=\"'modalBajaDonante-' + ${donante.id}\" role=\"dialog\" aria-modal=\"true\">\n" +
"  <a href=\"#\" class=\"fondoModal\" aria-label=\"Cancelar la baja del donante\" tabindex=\"-1\"></a>\n" +
"  <div class=\"contenidoModal contenidoModalAngosto\">\n" +
"    <header class=\"cabeceraModal\">\n" +
"      <div class=\"titulosModal\">\n" +
"        <h2 class=\"tituloModal\">Dar de baja</h2>\n" +
"        <p class=\"subtituloModalInfo\" th:text=\"${donante.nombre}\"></p>\n" +
"      </div>\n" +
"      <a href=\"#\" class=\"botonCerrarModal\" aria-label=\"Cancelar la baja del donante\">\n" +
"        <i class=\"fas fa-xmark\" aria-hidden=\"true\"></i>\n" +
"      </a>\n" +
"    </header>\n" +
"    <form class=\"formularioModal\" th:action=\"@{/personaAdministradora/donantes/{id}/baja(id=${donante.id})}\" method=\"post\">\n" +
"      <input type=\"hidden\" name=\"_method\" value=\"patch\"/>\n" +
"      <div class=\"cuerpoModal cuerpoConfirmacion\">\n" +
"        <span class=\"iconoConfirmacion\" aria-hidden=\"true\"><i class=\"fas fa-user-slash\"></i></span>\n" +
"        <p class=\"textoConfirmacion\">¿Confirmás la baja de <strong th:text=\"${donante.nombre}\"></strong>?</p>\n" +
"        <p class=\"detalleConfirmacion\">\n" +
"          Es una <strong>baja lógica</strong>: el donante deja de aparecer en los listados y no podrá recibir nuevas donaciones,\n" +
"          pero su historial y sus donaciones ya registradas se conservan. Podés reactivarlo cuando quieras.\n" +
"        </p>\n" +
"        <div class=\"grupoCampo\">\n" +
"          <label class=\"etiquetaCampo\" for=\"motivoBaja\">Motivo de la baja</label>\n" +
"          <div class=\"cajaSelectorFiltro\">\n" +
"            <select id=\"motivoBaja\" name=\"motivoBaja\" class=\"selectorFiltro\">\n" +
"              <option value=\"solicitud\" selected>A pedido del donante</option>\n" +
"              <option value=\"inactividad\">Inactividad prolongada</option>\n" +
"              <option value=\"datosInvalidos\">Datos de contacto inválidos</option>\n" +
"              <option value=\"duplicado\">Registro duplicado</option>\n" +
"              <option value=\"otro\">Otro</option>\n" +
"            </select>\n" +
"            <i class=\"fas fa-chevron-down iconoSelector\" aria-hidden=\"true\"></i>\n" +
"          </div>\n" +
"          <span class=\"textoAyuda\">Queda registrado en el historial administrativo.</span>\n" +
"        </div>\n" +
"      </div>\n" +
"      <div class=\"pieModal\">\n" +
"        <a href=\"#\" class=\"botonOpcion\">Cancelar</a>\n" +
"        <button type=\"submit\" class=\"botonOpcionCancelar\">\n" +
"          <i class=\"fas fa-user-slash\" aria-hidden=\"true\"></i> Dar de baja\n" +
"        </button>\n" +
"      </div>\n" +
"    </form>\n" +
"  </div>\n" +
"</div>\n" +
"\n" +
"<div class=\"capaModal\" th:id=\"'modalAltaDonante-' + ${donante.id}\" role=\"dialog\" aria-modal=\"true\">\n" +
"  <a href=\"#\" class=\"fondoModal\" aria-label=\"Cancelar el alta del donante\" tabindex=\"-1\"></a>\n" +
"  <div class=\"contenidoModal contenidoModalAngosto\">\n" +
"    <header class=\"cabeceraModal\">\n" +
"      <div class=\"titulosModal\">\n" +
"        <h2 class=\"tituloModal\">Dar de alta</h2>\n" +
"        <p class=\"subtituloModalInfo\" th:text=\"${donante.nombre}\"></p>\n" +
"      </div>\n" +
"      <a href=\"#\" class=\"botonCerrarModal\" aria-label=\"Cancelar el alta del donante\">\n" +
"        <i class=\"fas fa-xmark\" aria-hidden=\"true\"></i>\n" +
"      </a>\n" +
"    </header>\n" +
"    <form class=\"formularioModal\" th:action=\"@{/personaAdministradora/donantes/{id}/alta(id=${donante.id})}\" method=\"post\">\n" +
"      <input type=\"hidden\" name=\"_method\" value=\"patch\"/>\n" +
"      <div class=\"cuerpoModal cuerpoConfirmacion\">\n" +
"        <span class=\"iconoConfirmacion\" aria-hidden=\"true\"><i class=\"fas fa-user-check\"></i></span>\n" +
"        <p class=\"textoConfirmacion\">¿Confirmás el alta de <strong th:text=\"${donante.nombre}\"></strong>?</p>\n" +
"        <p class=\"detalleConfirmacion\">\n" +
"          El donante volverá a estar activo en el sistema, aparecerá en los listados y podrá volver a realizar donaciones y aparecer en el ranking público.\n" +
"        </p>\n" +
"      </div>\n" +
"      <div class=\"pieModal\">\n" +
"        <a href=\"#\" class=\"botonOpcion\">Cancelar</a>\n" +
"        <button type=\"submit\" class=\"botonOpcionCancelar\" style=\"background-color: #28a745; color: white;\">\n" +
"          <i class=\"fas fa-user-check\" aria-hidden=\"true\"></i> Dar de alta\n" +
"        </button>\n" +
"      </div>\n" +
"    </form>\n" +
"  </div>\n" +
"</div>\n";
        
        c = c.replace("</div>\n            </td>", "</div>\n" + newModales + "            </td>");
        
        Files.write(p, c.getBytes("UTF-8"));
    }
}