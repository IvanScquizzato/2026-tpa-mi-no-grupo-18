package ar.edu.utn.frba.dds.donacionesService.main.dtos.donacion;

import java.time.LocalDate;

public record CambiarEstadoRequest (String motivo, LocalDate fechaNuevoEstado, String nuevoEstado, String autorDelCambio){
}
