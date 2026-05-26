package ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.categoriaDonante;

import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Donante;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.donante.Insignia;
import ar.edu.utn.frba.dds.incentivosService.main.modelsEntities.mision.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class FactoryCategoriaDonante {

    // 1. Proveedores por defecto (Los que se usan en Producción)
    // Al usar "() ->", garantizamos que se ejecuten los "new" cada vez que se llama al .get()
    private static Supplier<List<Mision>> proveedorColaborador = () -> {
        List<Mision> lista = new ArrayList<>();
        lista.add(new MisionHabilDonador(new Insignia("Primer Paso - 5 Bienes"), 5.0));
        return lista;
    };

    private static Supplier<List<Mision>> proveedorSostenedor = () -> {
        List<Mision> lista = new ArrayList<>();
        lista.add(new MisionRacha(new Insignia("Constancia Solidaria"), 3.0));
        lista.add(new MisionCompletitud(new Insignia("Impacto Amplio"), 3.0));
        return lista;
    };

    private static Supplier<List<Mision>> proveedorTransformador = () -> {
        List<Mision> lista = new ArrayList<>();
        lista.add(new MisionHabilDonador(new Insignia("Mega Donador"), 500.0));
        return lista;
    };

    // 2. Setters estáticos para que los Tests puedan sobreescribir las misiones
    public static void setProveedorColaborador(Supplier<List<Mision>> proveedor) {
        proveedorColaborador = proveedor;
    }

    public static void setProveedorSostenedor(Supplier<List<Mision>> proveedor) {
        proveedorSostenedor = proveedor;
    }

    public static void setProveedorTransformador(Supplier<List<Mision>> proveedor) {
        proveedorTransformador = proveedor;
    }

    // 3. Método de creación principal
    public static CategoriaDonante crearCategoriaDonante(Donante donante, TipoCategoria tipo) {

        // Llamamos al .get() del proveedor correspondiente.
        // Esto instanciará objetos Mision frescos y únicos para este Donante.
        List<Mision> misionesNuevas = switch (tipo) {
            case COLABORADOR -> proveedorColaborador.get();
            case SOSTENEDOR -> proveedorSostenedor.get();
            case TRANSFORMADOR -> proveedorTransformador.get();
        };

        return new CategoriaDonante(0, misionesNuevas, tipo, donante);
    }
}
