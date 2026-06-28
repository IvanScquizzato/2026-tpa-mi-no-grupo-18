package ar.edu.utn.frba.dds.incentivos.main.modelsEntities.categoriaDonante;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaCompletada {
    private CategoriaDonante categoria;
    private LocalDate fechaDeComplecion;
}
