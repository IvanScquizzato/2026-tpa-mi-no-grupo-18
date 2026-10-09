import java.nio.file.*;
public class EditHtml2 {
    public static void main(String[] args) throws Exception {
        Path p = Paths.get("G:/Mi unidad/.UTN/DDSI/Java-projects/TP/2026-tpa-mi-no-grupo-18-1/front-end-app/src/main/resources/templates/personaAdministradora/gestionDeDonantes.html");
        String c = new String(Files.readAllBytes(p), "UTF-8");
        
        // Let's add the Alta modal by copying the Baja modal
        String bajaModal = c.substring(c.indexOf("<!-- ======================================================================\n       MODAL 2: BAJA LÓGICA DEL DONANTE"), c.indexOf("<!-- ======================================================================\n       MODAL 3: REPRESENTANTES"));
        
        String altaModal = bajaModal.replace("MODAL 2: BAJA LÓGICA DEL DONANTE", "MODAL ALTA LÓGICA DEL DONANTE")
            .replace("modalBajaDonante", "modalAltaDonante")
            .replace("tituloModalBajaDonante", "tituloModalAltaDonante")
            .replace("formularioBajaDonante", "formularioAltaDonante")
            .replace("Dar de baja", "Dar de alta")
            .replace("Cancelar la baja del donante", "Cancelar el alta del donante")
            .replace("la baja de <strong>", "el alta de <strong>")
            .replace("Es una <strong>baja lógica</strong>: el donante deja de aparecer en los listados y no podrá recibir nuevas donaciones,\n            pero su historial y sus donaciones ya registradas se conservan. Podés reactivarlo cuando quieras.", "El donante volverá a estar activo en el sistema, aparecerá en los listados y podrá volver a realizar donaciones y aparecer en el ranking público.")
            .replace("fa-user-slash", "fa-user-check")
            .replace("<div class=\"grupoCampo\">\n            <label class=\"etiquetaCampo\" for=\"motivoBaja\">Motivo de la baja</label>\n            <div class=\"cajaSelectorFiltro\">\n              <select id=\"motivoBaja\" name=\"motivoBaja\" class=\"selectorFiltro\">\n                <option value=\"solicitud\" selected>A pedido del donante</option>\n                <option value=\"inactividad\">Inactividad prolongada</option>\n                <option value=\"datosInvalidos\">Datos de contacto inválidos</option>\n                <option value=\"duplicado\">Registro duplicado</option>\n                <option value=\"otro\">Otro</option>\n              </select>\n              <i class=\"fas fa-chevron-down iconoSelector\" aria-hidden=\"true\"></i>\n            </div>\n            <span class=\"textoAyuda\">Queda registrado en el historial administrativo.</span>\n          </div>", "");
            
        // We need to set the buttons to standard hrefs to avoid Thymeleaf errors since we handle it with JS now
        c = c.replace("<a th:href=\"'#modalBajaDonante-' + \"", "<a href=\"#modalBajaDonante\" data-th-data-id=\"\" data-th-data-nombre=\"\"");
        c = c.replace("<a th:href=\"'#modalAltaDonante-' + \"", "<a href=\"#modalAltaDonante\" data-th-data-id=\"\" data-th-data-nombre=\"\"");
        
        c = c.replace("<!-- ======================================================================\n       MODAL 3: REPRESENTANTES", altaModal + "\n  <!-- ======================================================================\n       MODAL 3: REPRESENTANTES");
        
        // Add form actions and method
        c = c.replace("<form class=\"formularioModal\" id=\"formularioBajaDonante\">", "<form class=\"formularioModal\" id=\"formularioBajaDonante\" method=\"post\">\n        <input type=\"hidden\" name=\"_method\" value=\"patch\"/>");
        c = c.replace("<form class=\"formularioModal\" id=\"formularioAltaDonante\">", "<form class=\"formularioModal\" id=\"formularioAltaDonante\" method=\"post\">\n        <input type=\"hidden\" name=\"_method\" value=\"patch\"/>");
        
        // Add JS at the end
        String js = "<script>\n" +
        "document.addEventListener('DOMContentLoaded', function() {\n" +
        "    const botonesBaja = document.querySelectorAll('a[href=\"#modalBajaDonante\"]');\n" +
        "    const formBaja = document.getElementById('formularioBajaDonante');\n" +
        "    const tituloBaja = document.querySelector('#modalBajaDonante .subtituloModalInfo');\n" +
        "    const textoBaja = document.querySelector('#modalBajaDonante .textoConfirmacion strong');\n" +
        "    botonesBaja.forEach(btn => {\n" +
        "        btn.addEventListener('click', function() {\n" +
        "            const id = this.getAttribute('data-id');\n" +
        "            const nombre = this.getAttribute('data-nombre');\n" +
        "            formBaja.action = '/personaAdministradora/donantes/' + id + '/baja';\n" +
        "            if (tituloBaja) tituloBaja.textContent = nombre;\n" +
        "            if (textoBaja) textoBaja.textContent = nombre;\n" +
        "        });\n" +
        "    });\n" +
        "    const botonesAlta = document.querySelectorAll('a[href=\"#modalAltaDonante\"]');\n" +
        "    const formAlta = document.getElementById('formularioAltaDonante');\n" +
        "    const tituloAlta = document.querySelector('#modalAltaDonante .subtituloModalInfo');\n" +
        "    const textoAlta = document.querySelector('#modalAltaDonante .textoConfirmacion strong');\n" +
        "    botonesAlta.forEach(btn => {\n" +
        "        btn.addEventListener('click', function() {\n" +
        "            const id = this.getAttribute('data-id');\n" +
        "            const nombre = this.getAttribute('data-nombre');\n" +
        "            formAlta.action = '/personaAdministradora/donantes/' + id + '/alta';\n" +
        "            if (tituloAlta) tituloAlta.textContent = nombre;\n" +
        "            if (textoAlta) textoAlta.textContent = nombre;\n" +
        "        });\n" +
        "    });\n" +
        "});\n" +
        "</script>\n";
        
        c = c.replace("</th:block>\n</html>", "</th:block>\n" + js + "</html>");
        
        Files.write(p, c.getBytes("UTF-8"));
    }
}