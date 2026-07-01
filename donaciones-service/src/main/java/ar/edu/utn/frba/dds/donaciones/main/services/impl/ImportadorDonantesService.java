package ar.edu.utn.frba.dds.donaciones.main.services.impl;

import ar.edu.utn.frba.dds.donaciones.main.dtos.DonanteCsv.RegistroDonanteDto;
import ar.edu.utn.frba.dds.donaciones.main.services.LectorDonantes;

import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.TipoDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Humana;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Juridica;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class ImportadorDonantesService {

  private final LectorDonantes lectorDonantes;

  public List<Donante> importar(MultipartFile file) {
    try {
      // Obtenemos el flujo de datos del archivo y se lo pasamos al lector de donantes
      List<RegistroDonanteDto> registros = lectorDonantes.leerDonantes(file.getInputStream());

      List<Donante> donantes = new ArrayList<>();
      for (RegistroDonanteDto dto : registros) {
        Donante donante = mapearDonante(dto);
        donantes.add(donante);
      }
      return donantes;
    } catch (java.io.IOException e) {
      throw new ar.edu.utn.frba.dds.donaciones.main.exceptions.ImportacionException(
          "Error al leer el archivo CSV de donantes", e);
    }
  }

  private Donante mapearDonante(
      RegistroDonanteDto dto) {

    Donante donante = new Donante();

    if (dto.getTipoPersona() != null && dto.getTipoPersona().equalsIgnoreCase("HUMANA")) {
      Humana humana = crearHumana(dto);
      donante.setDatosDePersonaHumana(humana);
    } else if (dto.getTipoPersona() != null && dto.getTipoPersona().equalsIgnoreCase("JURIDICA")) {
      Juridica juridica = crearJuridica(dto);
      donante.setDatosDeEntidadRepresentada(juridica);
    }

    crearContactos(dto).forEach(donante::agregarContacto);

    return donante;
  }

  private Humana crearHumana(
      RegistroDonanteDto dto) {

    String[] datos = separarNombreApellido(
        dto.getNombreORazonSocial());

    Humana humana = new Humana();

    humana.setNombre(datos[0]);

    humana.setApellido(datos[1]);

    humana.setNumeroDeDocumento(dto.getDocumento());

    return humana;
  }

  private Juridica crearJuridica(
      RegistroDonanteDto dto) {

    Juridica juridica = new Juridica();

    juridica.setRazonSocial(
        dto.getNombreORazonSocial());

    return juridica;
  }

  private List<MedioDeContacto> crearContactos(
      RegistroDonanteDto dto) {

    List<MedioDeContacto> contactos = new ArrayList<>();

    if (dto.getEmail() != null &&
        !dto.getEmail().isBlank()) {

      MedioDeContacto email = new MedioDeContacto();

      email.setTipoDeContacto(
          TipoDeContacto.EMAIL);

      email.setValorDelContacto(
          dto.getEmail());

      contactos.add(email);
    }

    if (dto.getTelefono() != null &&
        !dto.getTelefono().isBlank()) {

      MedioDeContacto telefono = new MedioDeContacto();

      telefono.setTipoDeContacto(
          TipoDeContacto.SMS);

      telefono.setValorDelContacto(
          dto.getTelefono());

      contactos.add(telefono);
    }

    return contactos;
  }

  private String[] separarNombreApellido(
      String valor) {

    String[] partes = valor.trim()
        .split("\\s+", 2);

    if (partes.length < 2) {

      return new String[] {
          partes[0],
          ""
      };
    }

    return partes;
  }
}