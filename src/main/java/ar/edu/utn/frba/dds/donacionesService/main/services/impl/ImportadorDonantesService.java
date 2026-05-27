package ar.edu.utn.frba.dds.donacionesService.main.services.impl;

import ar.edu.utn.frba.dds.donacionesService.main.dtos.DonanteCsvDto;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.contactos.TipoDeContacto;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.Donante;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.Humana;
import ar.edu.utn.frba.dds.donacionesService.main.modelsEntities.donantes.Juridica;
import ar.edu.utn.frba.dds.donacionesService.main.utils.CsvHelper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class ImportadorDonantesService {

    private final CsvHelper csvHelper;

    public List<Donante> importar(MultipartFile file) {

        List<DonanteCsvDto> registros =
                csvHelper.parsear(file);

        List<Donante> donantes = new ArrayList<>();

        for (DonanteCsvDto dto : registros) {

            Donante donante = mapearDonante(dto);

            donantes.add(donante);
        }

        return donantes;
    }

    private Donante mapearDonante(
            DonanteCsvDto dto
    ) {

        Donante donante = new Donante();

        if(dto.getTipoPersona() != null && dto.getTipoPersona().equalsIgnoreCase("HUMANA")) {
            Humana humana = crearHumana(dto);
            donante.setDatosDePersonaHumana(humana);
        } else if(dto.getTipoPersona() != null && dto.getTipoPersona().equalsIgnoreCase("JURIDICA")) {
            Juridica juridica = crearJuridica(dto);
            donante.setDatosDeEntidadRepresentada(juridica);
        }

        crearContactos(dto).forEach(donante::agregarContacto);

        return donante;
    }

    private Humana crearHumana(
            DonanteCsvDto dto
    ) {

        String[] datos =
                separarNombreApellido(
                        dto.getNombreORazonSocial()
                );

        Humana humana = new Humana();

        humana.setNombre(datos[0]);

        humana.setApellido(datos[1]);

        humana.setNumeroDeDocumento(dto.getDocumento());

        return humana;
    }

    private Juridica crearJuridica(
            DonanteCsvDto dto
    ) {

        Juridica juridica = new Juridica();

        juridica.setRazonSocial(
                dto.getNombreORazonSocial()
        );

        return juridica;
    }

    private List<MedioDeContacto> crearContactos(
            DonanteCsvDto dto
    ) {

        List<MedioDeContacto> contactos =
                new ArrayList<>();

        if(dto.getEmail() != null &&
                !dto.getEmail().isBlank()) {

            MedioDeContacto email =
                    new MedioDeContacto();

            email.setTipoDeContacto(
                    TipoDeContacto.EMAIL
            );

            email.setValorDelContacto(
                    dto.getEmail()
            );

            contactos.add(email);
        }

        if(dto.getTelefono() != null &&
                !dto.getTelefono().isBlank()) {

            MedioDeContacto telefono =
                    new MedioDeContacto();

            telefono.setTipoDeContacto(
                    TipoDeContacto.TELEFONO
            );

            telefono.setValorDelContacto(
                    dto.getTelefono()
            );

            contactos.add(telefono);
        }

        return contactos;
    }

    private String[] separarNombreApellido(
            String valor
    ) {

        String[] partes =
                valor.trim()
                        .split("\\s+", 2);

        if(partes.length < 2) {

            return new String[]{
                    partes[0],
                    ""
            };
        }

        return partes;
    }
}