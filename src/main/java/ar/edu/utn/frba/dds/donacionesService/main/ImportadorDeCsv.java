package ar.edu.utn.frba.dds.donacionesService.main;

import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.ContactoEmail;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.ContactoTelefono;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.IDonante;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.PersonaHumana;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.PersonaJuridica;
import lombok.AllArgsConstructor;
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

@AllArgsConstructor
public class ImportadorDeCsv {
    public List<IDonante> ImportarCsv(MultipartFile file){

        if (file.isEmpty()) {
            throw new IllegalArgumentException("El archivo CSV está vacío.");
        }
        try{
            BOMInputStream bomInputStream = BOMInputStream.builder()
                    .setInputStream(file.getInputStream())
                    .get();

            Reader reader = new InputStreamReader(bomInputStream, StandardCharsets.UTF_8);

            CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
                    .setHeader()
                    .setIgnoreHeaderCase(true)
                    .setTrim(true)
                    .build();

            CSVParser parser = new CSVParser(reader, csvFormat);

            List<IDonante> donantes = new ArrayList<>();

            for (CSVRecord record : parser) {
                IDonante persona;
                if (Objects.equals(record.get("TipoPersona"), "HUMANA")){
                    persona =new PersonaHumana(
                            record.get("Nombre/Razón Social").split(" ")[0],
                            record.get("Nombre/Razón Social").split(" ")[1],
                            record.get("Documento")
                    );
                } else if (Objects.equals(record.get("TipoPersona"), "JURIDICA")) {
                    persona = new PersonaJuridica(
                            record.get("Nombre/Razón Social"),
                            record.get("Documento")
                    );
                }
                else{
                    throw new Exception();
                }
                if(!Objects.equals(record.get("Email"), "")) {
                    MedioDeContacto contacto = new ContactoEmail(record.get("Email"));
                    persona.getContactos().agregar(contacto);
                }
                if(!Objects.equals(record.get("Teléfono"), "")) {
                    MedioDeContacto contacto = new ContactoTelefono(record.get("Teléfono"));
                    persona.getContactos().agregar(contacto);
                }
                donantes.add(persona);
            }

            parser.close();
            reader.close();
            bomInputStream.close();
            this.imprimirDonantesImportados(donantes);
            return donantes;
        }
        catch (Exception e){
            System.err.println("Error al procesar el archivo CSV: " + e.getMessage());
            e.printStackTrace();
            return null;
        }

    }
    private void imprimirDonantesImportados(List<IDonante> donantes){

        for(IDonante donante : donantes){
            if (donante instanceof PersonaHumana) {
                System.out.print(((PersonaHumana) donante).getNombre() + " ");
                System.out.print(((PersonaHumana) donante).getApellido()+ " ");
                System.out.print(((PersonaHumana) donante).getDni()+ " ");

            }
            else if (donante instanceof PersonaJuridica){
                System.out.print(((PersonaJuridica) donante).getRazonSocial()+ " ");
                System.out.print(((PersonaJuridica) donante).getCuit()+ " ");
            }
            System.out.print(donante.getContactos().getContactos().getFirst().getValor()+ " ");
            System.out.print(donante.getContactos().getContactos().get(1).getValor());
            System.out.println();
        }

    }
}
