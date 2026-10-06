import os
import re
import shutil

base_dir = "G:/Mi unidad/.UTN/DDSI/Java-projects/TP/2026-tpa-mi-no-grupo-18-1/front-end-app"
maquetado_html_dir = os.path.join(base_dir, "src/main/resources/templates/personaAdministradora/maquetadoActualizado")
dest_html_dir = os.path.join(base_dir, "src/main/resources/templates/personaAdministradora")
maquetado_css_dir = os.path.join(base_dir, "src/main/resources/static/css/personaAdministradora/maquetadoActualizado")
dest_css_dir = os.path.join(base_dir, "src/main/resources/static/css/personaAdministradora")

# HTML files to migrate
html_files = [
    "asignacionDeDonaciones.html",
    "camiones.html",
    "gestionDeDonantes.html",
    "ranking.html",
    "registrarDonante.html",
    "registrarRepresentante.html",
    "registroDeDonaciones.html"
]

for html_file in html_files:
    src_path = os.path.join(maquetado_html_dir, html_file)
    if not os.path.exists(src_path):
        continue
    
    with open(src_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # Extract main content
    main_match = re.search(r'<main class="seccionPrincipal">(.*?)</main>', content, re.DOTALL)
    main_content = main_match.group(1) if main_match else ""
    
    # Extract CSS references (we expect it to be linked as <link rel="stylesheet" href="../styles/algo.css"> or similar)
    # The raw html has <link rel="stylesheet" href="../styles/camiones.css">
    css_name = html_file.replace('.html', '.css')
    
    thymeleaf_template = f"""<html th:replace="~{{layout/basePersonaAdministradora :: html}}">
<main th:fragment="contenido" class="seccionPrincipal">
{main_content}
</main>
<th:block th:fragment="estilosExtra">
    <link rel="stylesheet" href="/css/personaAdministradora/global.css">
    <link rel="stylesheet" href="/css/personaAdministradora/{css_name}">
</th:block>
</html>"""

    dest_path = os.path.join(dest_html_dir, html_file)
    with open(dest_path, 'w', encoding='utf-8') as f:
        f.write(thymeleaf_template)
    print(f"Migrated {html_file}")

# Move all CSS files
if os.path.exists(maquetado_css_dir):
    for css_file in os.listdir(maquetado_css_dir):
        if css_file.endswith(".css"):
            src_path = os.path.join(maquetado_css_dir, css_file)
            dest_path = os.path.join(dest_css_dir, css_file)
            shutil.copy2(src_path, dest_path)
            print(f"Copied CSS {css_file}")

