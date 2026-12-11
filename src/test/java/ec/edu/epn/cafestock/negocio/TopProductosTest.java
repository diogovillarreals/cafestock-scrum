package ec.edu.epn.cafestock.negocio;

import ec.edu.epn.cafestock.modelo.ProductoVendido;
import ec.edu.epn.cafestock.modelo.VentaRegistrada;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TopProductosTest {

    private final CalculadoraReporteVentas calculadora = new CalculadoraReporteVentas();

    // HU-A4-CP8
    @Test
    void existenExactamenteCincoProductosVendidos() {
        // Arrange
        List<VentaRegistrada> ventas = ventasDelPeriodo(1);

        // Act
        var resultado = calculadora.obtenerTop5(ventas, fecha(1), fecha(7));

        // Assert
        assertEquals(List.of(
                new ProductoVendido("CAF-01", "Café molido", 7),
                new ProductoVendido("TE-01", "Té verde", 5),
                new ProductoVendido("CAF-02", "Café frío", 3),
                new ProductoVendido("CHO-01", "Chocolate", 3),
                new ProductoVendido("PAN-01", "Pan integral", 2)
        ), resultado);
    }

    // HU-A4-CP9
    @Test
    void ordenaProductosEmpatadosPorNombre() {
        // Arrange
        List<VentaRegistrada> ventas = ventasDelPeriodo(1);

        // Act
        var resultado = calculadora.obtenerTop5(ventas, fecha(1), fecha(3));

        // Assert
        assertEquals(List.of(
                new ProductoVendido("CAF-02", "Café frío", 3),
                new ProductoVendido("CAF-01", "Café molido", 3)
        ), resultado);
    }

    // HU-A4-CP10
    @Test
    void existenMenosDeCincoProductosVendidos() {
        // Arrange
        List<VentaRegistrada> ventas = ventasDelPeriodo(1);

        // Act
        var resultado = calculadora.obtenerTop5(ventas, fecha(4), fecha(5));

        // Assert
        assertEquals(List.of(
                new ProductoVendido("TE-01", "Té verde", 5),
                new ProductoVendido("CAF-01", "Café molido", 4)
        ), resultado);
    }

    // HU-A4-CP11
    @Test
    void existenMasDeCincoProductosVendidos() {
        // Arrange
        List<VentaRegistrada> ventas = ventasDelPeriodo(1);

        // Act
        var resultado = calculadora.obtenerTop5(ventas, fecha(1), fecha(10));

        // Assert
        assertEquals(List.of(
                new ProductoVendido("CAF-01", "Café molido", 7),
                new ProductoVendido("CAF-02", "Café frío", 5),
                new ProductoVendido("TE-01", "Té verde", 5),
                new ProductoVendido("CHO-01", "Chocolate", 3),
                new ProductoVendido("PAN-01", "Pan integral", 2)
        ), resultado);
    }

    // HU-A4-CP13
    @Test
    void desempataAntesDeLimitarAlQuintoPuesto() {
        // Arrange: variante independiente con dos unidades de Galleta.
        List<VentaRegistrada> ventas = ventasDelPeriodo(2);

        // Act
        var resultado = calculadora.obtenerTop5(ventas, fecha(1), fecha(10));

        // Assert
        assertEquals(List.of(
                new ProductoVendido("CAF-01", "Café molido", 7),
                new ProductoVendido("CAF-02", "Café frío", 5),
                new ProductoVendido("TE-01", "Té verde", 5),
                new ProductoVendido("CHO-01", "Chocolate", 3),
                new ProductoVendido("GAL-01", "Galleta", 2)
        ), resultado);
    }

    // Datos de referencia del documento de contexto compartido, página 7.
    private List<VentaRegistrada> ventasDelPeriodo(int unidadesGalleta) {
        return List.of(
                venta(1, 1, "CAF-01", "Café molido", 3, "6.00"),
                venta(2, 3, "CAF-02", "Café frío", 3, "9.00"),
                venta(3, 4, "CAF-01", "Café molido", 4, "8.00"),
                venta(4, 5, "TE-01", "Té verde", 5, "5.00"),
                venta(5, 6, "PAN-01", "Pan integral", 2, "1.60"),
                venta(6, 7, "CHO-01", "Chocolate", 3, "7.50"),
                venta(7, 8, "GAL-01", "Galleta", unidadesGalleta,
                        unidadesGalleta == 1 ? "0.50" : "1.00"),
                venta(8, 10, "CAF-02", "Café frío", 2, "6.00")
        );
    }

    private VentaRegistrada venta(long numero, int dia, String codigo,
            String nombre, int cantidad, String total) {
        return new VentaRegistrada(numero, fecha(dia), codigo, nombre,
                cantidad, new BigDecimal(total));
    }

    private LocalDate fecha(int dia) {
        return LocalDate.of(2026, 12, dia);
    }
}
