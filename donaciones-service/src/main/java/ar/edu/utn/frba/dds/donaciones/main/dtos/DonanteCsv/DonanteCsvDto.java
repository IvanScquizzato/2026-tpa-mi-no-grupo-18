package ar.edu.utn.frba.dds.donaciones.main.dtos.DonanteCsv;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DonanteCsvDto {

    private String tipoPersona;

    private String tipoDoc;

    private String documento;

    private String nombreORazonSocial;

    private String email;

    private String telefono;
}