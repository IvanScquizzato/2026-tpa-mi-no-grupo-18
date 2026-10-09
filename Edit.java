import java.nio.file.*; 
public class Edit { 
    public static void main(String[] args) throws Exception { 
        Path p = Paths.get("G:/Mi unidad/.UTN/DDSI/Java-projects/TP/2026-tpa-mi-no-grupo-18-1/donaciones-service/src/main/java/ar/edu/utn/frba/dds/donaciones/main/services/impl/DonanteServiceImpl.java"); 
        String c = new String(Files.readAllBytes(p), "UTF-8"); 
        c = c.replace("donanteRepository.findByIdUsuarioAuth(idUsuarioAuth)", "donanteRepository.findByIdUsuarioAuthActivo(idUsuarioAuth)");
        c = c.replace("new RuntimeException(\"No se encontr\u00c3\u00b3 donante con idUsuarioAuth \"", "new RuntimeException(\"No se encontr\u00c3\u00b3 donante activo con idUsuarioAuth \"");
        c = c.replace("donanteRepository.findAll().stream()", "donanteRepository.findAllActivos().stream()");
        c = c.replace("Donante donante = this.obtenerDonante(id);\r\n        return this.mapear(donante);", "Donante donante = this.obtenerDonanteActivo(id);\r\n        return this.mapear(donante);");
        c = c.replace("Donante donante = this.obtenerDonante(id);\n        return this.mapear(donante);", "Donante donante = this.obtenerDonanteActivo(id);\n        return this.mapear(donante);");
        c = c.replace("public Donante obtenerDonante(Long id) {", "public Donante obtenerDonanteActivo(Long id) {\n        return donanteRepository.findByIdActivo(id)\n                .orElseThrow(() -> new ResourceNotFoundException(\"No se encontr\u00c3\u00b3 donante activo con id \" + id));\n    }\n\n    public Donante obtenerDonante(Long id) {");
        c = c.replace("donanteRepository.findAll();\r\n\r\n        for", "donanteRepository.findAllActivos();\r\n\r\n        for");
        c = c.replace("donanteRepository.findAll();\n\n        for", "donanteRepository.findAllActivos();\n\n        for");
        c = c.replace("Donante donante = this.obtenerDonante(usuariosId);\r\n        return donante.getContactos()", "Donante donante = this.obtenerDonanteActivo(usuariosId);\r\n        return donante.getContactos()");
        c = c.replace("Donante donante = this.obtenerDonante(usuariosId);\n        return donante.getContactos()", "Donante donante = this.obtenerDonanteActivo(usuariosId);\n        return donante.getContactos()");
        Files.write(p, c.getBytes("UTF-8")); 
    } 
}