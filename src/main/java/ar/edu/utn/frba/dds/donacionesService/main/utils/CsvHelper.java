package ar.edu.utn.frba.dds.donacionesService.main.utils;

import ar.edu.utn.frba.dds.donacionesService.main.dtos.DonanteCsvDto;
import ar.edu.utn.frba.dds.donacionesService.main.exceptions.ImportacionException;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.io.input.BOMInputStream;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class CsvHelper {

    public List<DonanteCsvDto> parsear(MultipartFile file) {

        if(file.isEmpty()) {
            throw new ImportacionException(
                    "El archivo CSV está vacío"
            );
        }

        List<DonanteCsvDto> registros = new ArrayList<>();

        try (
                BOMInputStream bomInputStream =
                        BOMInputStream.builder()
                                .setInputStream(file.getInputStream())
                                .get();

                Reader reader = new InputStreamReader(
                        bomInputStream,
                        StandardCharsets.UTF_8
                );

                CSVParser parser = CSVFormat.DEFAULT.builder()
                        .setHeader()
                        .setIgnoreHeaderCase(true)
                        .setTrim(true)
                        .build()
                        .parse(reader)
        ) {

            for (CSVRecord record : parser) {

                DonanteCsvDto dto = new DonanteCsvDto();

                dto.setTipoPersona(
                        record.get("TipoPersona")
                );

                dto.setTipoDoc(
                        record.get("TipoDoc")
                );

                dto.setDocumento(
                        record.get("Documento")
                );

                dto.setNombreORazonSocial(
                        record.get("Nombre/Razón Social")
                );

                dto.setEmail(
                        record.get("Email")
                );

                dto.setTelefono(
                        record.get("Teléfono")
                );

                registros.add(dto);
            }

            return registros;

        } catch (Exception e) {

            throw new ImportacionException(
                    "Error procesando archivo CSV",
                    e
            );
        }
    }
}