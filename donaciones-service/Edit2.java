import java.nio.file.*;
public class Edit2 {
    public static void main(String[] args) throws Exception {
        Path p = Paths.get("G:/Mi unidad/.UTN/DDSI/Java-projects/TP/2026-tpa-mi-no-grupo-18-1/donaciones-service/src/main/java/ar/edu/utn/frba/dds/donaciones/main/services/impl/DonanteServiceImpl.java");
        String c = new String(Files.readAllBytes(p), "UTF-8");
        c = c.replace("donante.getContactos() == null ? List.of() : donante.getContactos().stream().map(contacto -> new MedioDeContactoDTO(contacto.getTipoDeContacto(), contacto.getValorDelContacto())).toList(),\n                tipo", "donante.getContactos() == null ? List.of() : donante.getContactos().stream().map(contacto -> new MedioDeContactoDTO(contacto.getTipoDeContacto(), contacto.getValorDelContacto())).toList(),\n                tipo,\n                donante.getEstaActivo()");
        c = c.replace("donante.getContactos() == null ? List.of() : donante.getContactos().stream().map(contacto -> new MedioDeContactoDTO(contacto.getTipoDeContacto(), contacto.getValorDelContacto())).toList(),\r\n                tipo", "donante.getContactos() == null ? List.of() : donante.getContactos().stream().map(contacto -> new MedioDeContactoDTO(contacto.getTipoDeContacto(), contacto.getValorDelContacto())).toList(),\r\n                tipo,\r\n                donante.getEstaActivo()");
        Files.write(p, c.getBytes("UTF-8"));
    }
}