package ar.edu.utn.frba.dds.donaciones.main.services.impl;

import ar.edu.utn.frba.dds.donaciones.main.dtos.DonanteCsv.RegistroDonanteDto;
import ar.edu.utn.frba.dds.donaciones.main.exceptions.ImportacionException;
import ar.edu.utn.frba.dds.donaciones.main.services.LectorDonantes;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.input.BOMInputStream;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LectorDonantesOpenCsv implements LectorDonantes {

  @Override
  public List<RegistroDonanteDto> leerDonantes(InputStream inputStream) {
    long inicioMs = System.currentTimeMillis();
    log.debug("[Flujo 1] Iniciando lectura y parseo de archivo CSV de donantes con OpenCSV (UTF-8 / BOM).");
    // try-with-resources para asegurar que el InputStream se cierre automáticamente
    try (
        // BOMInputStream para manejar el BOM (Byte Order Mark) si está presente
        BOMInputStream bomInputStream = BOMInputStream.builder()
            .setInputStream(inputStream)
            .get();

        // Reader para leer el flujo de entrada con codificacion UTF-8
        Reader reader = new InputStreamReader(bomInputStream, StandardCharsets.UTF_8)) {
      // API de OpenCSV para mapear el CSV a objetos RegistroDonanteDto
      CsvToBean<RegistroDonanteDto> csvToBean = new CsvToBeanBuilder<RegistroDonanteDto>(reader)
          .withType(RegistroDonanteDto.class) // Clase a la que mapea
          .withIgnoreLeadingWhiteSpace(true) // Ignora espacios en blanco al inicio de los campos
          .withIgnoreEmptyLine(true)
          .build();

      // Retorna la lista de objetos mapeados desde el CSV
      List<RegistroDonanteDto> registros = csvToBean.parse();
      long duracionMs = System.currentTimeMillis() - inicioMs;
      if (registros.isEmpty()) {
        log.warn("[Flujo 1] OpenCSV finalizó el parseo sin encontrar registros de donantes ({} ms).", duracionMs);
      } else {
        log.info("[Flujo 1] Parseo CSV con OpenCSV completado: {} registros leídos en {} ms.", registros.size(), duracionMs);
      }
      return registros;
    } catch (Exception e) {
      log.error("[Flujo 1] Error al leer o parsear el archivo CSV de donantes con OpenCSV: {}", e.getMessage(), e);
      throw new ImportacionException("Error al leer el archivo CSV de donantes con OpenCSV", e);
    }
  }
}
