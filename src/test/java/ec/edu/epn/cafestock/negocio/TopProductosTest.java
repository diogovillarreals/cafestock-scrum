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

    @Test
    void cp8ExistenExactamenteCincoProductosVendidos() {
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

    @Test
    void cp9ProductosEmpatadosEnUnidadesVendidas() {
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

    @Test
    void cp10ExistenMenosDeCincoProductosVendidos() {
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

    @Test
    void cp11ExistenMasDeCincoProductosVendidos() {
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

    @Test
    void cp13EmpateEnElQuintoPuesto() {
        // Arrange: Galleta ahora tiene dos unidades y empata con Pan integral.
        List<VentaRegistrada> ventas = ventasDelPeriodo(2);

        // Act
        var resultado = calculadora.obtenerTop5(ventas, fecha(1), fecha(10));

        // Assert: Galleta debe entrar antes de Pan integral por nombre.
        assertEquals(List.of(
                new ProductoVendido("CAF-01", "Café molido", 7),
                new ProductoVendido("CAF-02", "Café frío", 5),
                new ProductoVendido("TE-01", "Té verde", 5),
                new ProductoVendido("CHO-01", "Chocolate", 3),
                new ProductoVendido("GAL-01", "Galleta", 2)
        ), resultado);
    }

    private List<VentaRegistrada> ventasDelPeriodo(int unidadesGalleta) {
        return List.of(
                new VentaRegistrada(1, LocalDate.of(2026, 11, 30),
                        "CAF-01", "Café molido", 20, new BigDecimal("40.00")),
                venta(2, 1, "CAF-01", "Café molido", 3, "6.00"),
                venta(3, 3, "CAF-02", "Café frío", 3, "9.00"),
                venta(4, 4, "CAF-01", "Café molido", 4, "8.00"),
                venta(5, 5, "TE-01", "Té verde", 5, "5.00"),
                venta(6, 6, "CHO-01", "Chocolate", 3, "12.00"),
                venta(7, 7, "PAN-01", "Pan integral", 2, "2.00"),
                venta(8, 8, "GAL-01", "Galleta", unidadesGalleta,
                        unidadesGalleta == 1 ? "0.50" : "1.00"),
                venta(9, 10, "CAF-02", "Café frío", 2, "6.00"),
                venta(10, 13, "TE-01", "Té verde", 20, "20.00")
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
