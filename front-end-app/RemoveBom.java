import java.nio.file.*;
public class RemoveBom {
    public static void main(String[] args) throws Exception {
        String[] files = {
            "G:/Mi unidad/.UTN/DDSI/Java-projects/TP/2026-tpa-mi-no-grupo-18-1/front-end-app/src/main/java/ar/edu/utn/frba/dds/front_end_app/dto/donante/DonanteDto.java"
        };
        for (String file : files) {
            Path p = Paths.get(file);
            byte[] bytes = Files.readAllBytes(p);
            String content = new String(bytes, "UTF-8");
            if (content.startsWith("\uFEFF")) {
                content = content.substring(1);
                Files.write(p, content.getBytes("UTF-8"));
            }
        }
    }
}