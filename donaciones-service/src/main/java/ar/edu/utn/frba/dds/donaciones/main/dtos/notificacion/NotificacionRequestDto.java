package ar.edu.utn.frba.dds.donaciones.main.dtos.notificacion;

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
    private Long idDestinatarioOrigen;
    private String tipoDestinatario;
    private String nombre;
    private String mensaje;
    private List<MedioDeContactoDto> contactos;
    private String detalleDonacion;
    private String nombreEntidad;
}
