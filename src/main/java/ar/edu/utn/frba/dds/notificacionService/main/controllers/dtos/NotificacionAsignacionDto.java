package ar.edu.utn.frba.dds.notificacionService.main.controllers.dtos;

import ar.edu.utn.frba.dds.notificacionService.main.services.dtos.MedioDeContactoDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NotificacionAsignacionDto {
    private String nombre;
    private List<MedioDeContactoDto> contactos;
    private String detalleDonacion;
    private String nombreEntidad; // Solo usado para notificar al donante
}
