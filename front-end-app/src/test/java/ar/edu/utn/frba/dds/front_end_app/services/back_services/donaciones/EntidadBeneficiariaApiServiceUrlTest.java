package ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class EntidadBeneficiariaApiServiceUrlTest {

    @Test
    @DisplayName("Sin filtros la URL no lleva query params")
    void testSinFiltros() {
        assertEquals("http://base/donaciones-service/entidades-beneficiarias",
                EntidadBeneficiariaApiService.construirUrl("http://base/donaciones-service", null, null));
        assertEquals("http://base/donaciones-service/entidades-beneficiarias",
                EntidadBeneficiariaApiService.construirUrl("http://base/donaciones-service", "  ", ""));
    }

    @Test
    @DisplayName("Con filtros la URL lleva busqueda y tipo")
    void testConFiltros() {
        assertEquals("http://base/donaciones-service/entidades-beneficiarias?busqueda=vida&tipo=Salud",
                EntidadBeneficiariaApiService.construirUrl("http://base/donaciones-service", "vida", "Salud"));
    }

    @Test
    @DisplayName("Valores con espacios y acentos se encodean")
    void testEncoding() {
        String url = EntidadBeneficiariaApiService.construirUrl(
                "http://base/donaciones-service", "comedor los bajitos", "Educación");
        assertFalse(url.contains(" "));
        assertEquals("http://base/donaciones-service/entidades-beneficiarias"
                        + "?busqueda=comedor%20los%20bajitos&tipo=Educaci%C3%B3n",
                url);
    }
}
