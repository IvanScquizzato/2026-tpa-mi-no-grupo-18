package ar.edu.utn.frba.dds.donacionesServices.main;


import ar.edu.utn.frba.dds.donacionesService.main.ImportadorDeCsv;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.IDonante;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.PersonaHumana;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.PersonaJuridica;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;


public class ImportadorDeCsvTest {

    private ImportadorDeCsv importadorDeCsv;

    private MultipartFile archivoCsvMock;

    @BeforeEach
    void setup() throws Exception{
        importadorDeCsv = new ImportadorDeCsv();

        Path path = Paths.get(ClassLoader
                .getSystemResource("donacionesService/donantes_import_20000_UTF8_BOM.csv")
                .toURI());

        byte[] content = Files.readAllBytes(path);

        archivoCsvMock = new MockMultipartFile(
                "file", // el nombre del parámetro que suele esperar el controller
                "donantes_import_20000_UTF8_BOM.csv",
                "text/csv",
                content
        );

    }
    @Test
    void ImportadorTest(){

        List<IDonante> resultado = importadorDeCsv.ImportarCsv(archivoCsvMock);

        assertNotNull(resultado);
        assertEquals(20000, resultado.size());

    }
}
