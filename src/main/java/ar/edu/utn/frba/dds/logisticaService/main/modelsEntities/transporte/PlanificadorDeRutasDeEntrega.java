package ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.transporte;

import ar.edu.utn.frba.dds.logisticaService.main.modelsEntities.actores.EntidadBeneficiaria;
import java.util.List;

public class PlanificadorDeRutasDeEntrega {

    public PlanificadorDeRutasDeEntrega() {}

    /**
     * Requerimiento: El planificador debe correr de noche o en horarios que no pisen el uso normal del sistema.
     * Este método se encargará de asignar las donaciones pendientes a los camiones disponibles.
     */
    public void planificarRutas(List<EntidadBeneficiaria> entidadesBeneficiarias, List<Camion> camionesDisponibles) {
        // TODO: Implementar lógica de optimización de rutas (Persona 2)
        // 1. Agrupar donaciones pendientes de las entidades.
        // 2. Llamar al Adapter del Optimizador Externo.
        // 3. Crear las Rutas, Paradas y Entregas correspondientes.
        // 4. Asignar las Rutas a los Camiones.
    }
}
