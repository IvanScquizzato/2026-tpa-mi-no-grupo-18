package ar.edu.utn.frba.dds.donacionesService.main;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.ContactoEmail;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.ContactoTelefono;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.Donante;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.Humana;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.Juridica;
import lombok.NoArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.io.input.BOMInputStream;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@NoArgsConstructor
public class ImportadorDeCsv {
    public List<Donante> ImportarCsv(MultipartFile file) {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("El archivo CSV está vacío.");
        }

        try (
                BOMInputStream bomInputStream = BOMInputStream.builder()
                        .setInputStream(file.getInputStream())
                        .get();
                Reader reader = new InputStreamReader(bomInputStream, StandardCharsets.UTF_8);
                CSVParser parser = CSVFormat.DEFAULT.builder()
                        .setHeader()
                        .setIgnoreHeaderCase(true)
                        .setTrim(true)
                        .build()
                        .parse(reader)
        ) {

            List<Donante> donantes = new ArrayList<>();

            for (CSVRecord record : parser) {
                Donante donante = mapearDonante(record);
                donantes.add(donante);
            }

            imprimirDonantesImportados(donantes);
            return donantes;

        } catch (Exception e) {
            throw new RuntimeException("Error al procesar el archivo CSV: " + e.getMessage(), e);
        }
    }

    private Donante mapearDonante(CSVRecord record) {
        Donante donante = new Donante();

        String tipoPersona = record.get("TipoPersona");
        if (Objects.equals(tipoPersona, "HUMANA")) {
            Humana humana = mapearHumana(record.get("Nombre/Razón Social"), record.get("Documento"));
            donante.setDatosDePersonaHumana(humana);
        } else if (Objects.equals(tipoPersona, "JURIDICA")) {
            Juridica juridica = mapearJuridica(record.get("Nombre/Razón Social"), record.get("Documento"));
            donante.setDatosDeEntidadRepresentada(juridica);
        } else {
            throw new IllegalArgumentException("Tipo de persona inválido: " + tipoPersona);
        }

        if (!Objects.equals(record.get("Email"), "")) {
            MedioDeContacto contacto = new ContactoEmail(record.get("Email"));
            donante.agregarContacto(contacto);
        }

        if (!Objects.equals(record.get("Teléfono"), "")) {
            MedioDeContacto contacto = new ContactoTelefono(record.get("Teléfono"));
            donante.agregarContacto(contacto);
        }

        return donante;
    }

    private Humana mapearHumana(String nombreORazonSocial, String documento) {
        String[] partes = nombreORazonSocial.trim().split("\\s+", 2);
        String nombre = partes[0];
        String apellido = partes.length > 1 ? partes[1] : "";

        Humana humana = new Humana();
        humana.setNombre(nombre);
        humana.setApellido(apellido);
        humana.setNumeroDeDocumento(documento);
        return humana;
    }

    private Juridica mapearJuridica(String razonSocial, String documento) {
        Juridica juridica = new Juridica();
        juridica.setRazonSocial(razonSocial);
        return juridica;
    }

    private void imprimirDonantesImportados(List<Donante> donantes) {
        for (Donante donante : donantes) {
            if (donante.getDatosDePersonaHumana() != null) {
                System.out.print(donante.getDatosDePersonaHumana().getNombre() + " ");
                System.out.print(donante.getDatosDePersonaHumana().getApellido() + " ");
            } else if (donante.getDatosDeEntidadRepresentada() != null) {
                System.out.print(donante.getDatosDeEntidadRepresentada().getRazonSocial() + " ");
            }

            if (!donante.getContactos().isEmpty()) {
                System.out.print(donante.getContactos().get(0).getValor());
            }
            System.out.println();
        }
    }
}
