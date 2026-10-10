import java.nio.file.*;
public class RemoveBom {
    public static void main(String[] args) throws Exception {
        String[] files = {
            "G:/Mi unidad/.UTN/DDSI/Java-projects/TP/2026-tpa-mi-no-grupo-18-1/donaciones-service/src/main/java/ar/edu/utn/frba/dds/donaciones/main/dtos/donantes/DonanteResponse.java"
        };
        for (String file : files) {
            Path p = Paths.get(file);
            byte[] bytes = Files.readAllBytes(p);
            String content = new String(bytes, "UTF-8");
            if (content.startsWith("\uFEFF")) {
                content = content.substring(1);
                Files.write(p, content.getBytes("UTF-8"));
                System.out.println("Removed BOM from " + file);
            }
        }
    }
}