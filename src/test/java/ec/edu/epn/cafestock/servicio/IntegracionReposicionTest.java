package ec.edu.epn.cafestock.servicio;

import ec.edu.epn.cafestock.modelo.Producto;
import ec.edu.epn.cafestock.modelo.SugerenciaReposicion;
import ec.edu.epn.cafestock.modelo.VentaRegistrada;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IntegracionReposicionTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 10);
    private static final Producto CAFE =
            new Producto("CAF-01", "Café", BigDecimal.ONE, 4, 1);
    private static final Producto TE =
            new Producto("TE-01", "Té", BigDecimal.ONE, 2, 1);

    private final ServicioReposicion servicio = new ServicioReposicion();

    // CP1, CP2 y CP3. Del 4 al 10 de diciembre, incluidos ambos días.
    @Test
    void calculaCadaProductoConLasVentasDeLosUltimosSieteDias() {
        List<VentaRegistrada> ventas = List.of(
                venta(1, 3, CAFE, 70),
                venta(2, 4, CAFE, 7),
                venta(3, 10, CAFE, 7),
                venta(4, 11, CAFE, 14),
                venta(5, 8, TE, 7));

        var resultado = servicio.generarSugerencias(
                List.of(CAFE, TE), ventas, 5, HOY);

        assertEquals(List.of(
                new SugerenciaReposicion("CAF-01", "Café", 4, 2.0, 6),
                new SugerenciaReposicion("TE-01", "Té", 2, 1.0, 3)
        ), resultado);
    }

    // CP4
    @Test
    void redondeaHaciaArribaSinRedondearAntesElPromedio() {
        var resultado = servicio.generarSugerencias(
                List.of(TE), List.of(venta(1, 10, TE, 10)), 3, HOY);

        assertEquals(1, resultado.size());
        assertEquals(10.0 / 7.0, resultado.get(0).promedioDiario(), 0.000001);
        assertEquals(3, resultado.get(0).unidadesAPedir());
    }

    // CP5
    @Test
    void sugiereCeroSiElStockCubreLaDemanda() {
        var resultado = servicio.generarSugerencias(
                List.of(CAFE), List.of(venta(1, 9, CAFE, 7)), 3, HOY);

        assertEquals(List.of(
                new SugerenciaReposicion("CAF-01", "Café", 4, 1.0, 0)
        ), resultado);
    }

    // CP6
    @Test
    void incluyeLosProductosSinVentasConSugerenciaCero() {
        var resultado = servicio.generarSugerencias(
                List.of(CAFE), List.of(), 5, HOY);

        assertEquals(List.of(
                new SugerenciaReposicion("CAF-01", "Café", 4, 0.0, 0)
        ), resultado);
    }

    // CP7 y CP8
    @ParameterizedTest
    @ValueSource(ints = {1, 30})
    void aceptaLosLimitesDeDias(int dias) {
        var resultado = servicio.generarSugerencias(
                List.of(TE), List.of(venta(1, 10, TE, 21)), dias, HOY);

        assertEquals(1, resultado.size());
        assertEquals(3 * dias - 2, resultado.get(0).unidadesAPedir());
    }

    // CP9, CP10 y CP11
    @ParameterizedTest
    @ValueSource(ints = {0, 31, -2})
    void rechazaDiasInvalidosInclusoSinProductos(int dias) {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.generarSugerencias(List.of(), List.of(), dias, HOY));
    }

    private static VentaRegistrada venta(long numero, int dia, Producto producto,
            int cantidad) {
        return new VentaRegistrada(numero, HOY.withDayOfMonth(dia),
                producto.getCodigo(), producto.getNombre(), cantidad,
                producto.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
    }
}
