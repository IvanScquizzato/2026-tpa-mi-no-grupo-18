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
public class NotificacionRequestDto {
    private String nombre;
    private String mensaje;
    private List<MedioDeContactoDto> contactos;

    // Campos opcionales para notificaciones de dominio (Asignaciones)
    private String detalleDonacion;
    private String nombreEntidad;
}
