package ec.edu.epn.cafestock.servicio;

import ec.edu.epn.cafestock.modelo.ProductoVendido;
import ec.edu.epn.cafestock.modelo.ReporteVentas;
import ec.edu.epn.cafestock.modelo.VentaRegistrada;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;

class IntegracionReporteVentasTest {

    private final ServicioReporteVentas servicio = new ServicioReporteVentas();

    // Datos de referencia de la HU-A4.
    private static final List<VentaRegistrada> VENTAS = List.of(
            venta(1, 1, "CAF-01", "Café molido", 3, "6.00"),
            venta(2, 3, "CAF-02", "Café frío", 3, "9.00"),
            venta(3, 4, "CAF-01", "Café molido", 4, "8.00"),
            venta(4, 5, "TE-01", "Té verde", 5, "5.00"),
            venta(5, 6, "PAN-01", "Pan integral", 2, "1.60"),
            venta(6, 7, "CHO-01", "Chocolate", 3, "7.50"),
            venta(7, 8, "GAL-01", "Galleta", 1, "0.50"),
            venta(8, 10, "CAF-02", "Café frío", 2, "6.00"),
            venta(9, 9, "GAL-01", "Galleta", 1, "0.50")
    );

    // HU-A4: total y ranking del mismo periodo (CP8).
    @Test
    void generaReporteConTotalYRankingDelMismoPeriodo() {
        // Arrange
        LocalDate inicio = fecha(1);
        LocalDate fin = fecha(7);
        List<ProductoVendido> rankingEsperado = List.of(
                new ProductoVendido("CAF-01", "Café molido", 7),
                new ProductoVendido("TE-01", "Té verde", 5),
                new ProductoVendido("CAF-02", "Café frío", 3),
                new ProductoVendido("CHO-01", "Chocolate", 3),
                new ProductoVendido("PAN-01", "Pan integral", 2)
        );

        // Act
        ReporteVentas reporte = servicio.generarReporte(inicio, fin, VENTAS);

        // Assert
        assertAll(
                () -> assertEquals(new BigDecimal("37.10"), reporte.totalVentas()),
                () -> assertEquals(rankingEsperado, reporte.productosMasVendidos())
        );
    }

    // HU-A4-CP7: al cambiar de periodo, no conserva resultados anteriores.
    @Test
    void consultaSinVentasDespuesDeUnaConsultaConVentas() {
        // Arrange
        ReporteVentas reporteAnterior = servicio.generarReporte(
                fecha(1), fecha(7), VENTAS);
        assertEquals(new BigDecimal("37.10"), reporteAnterior.totalVentas());

        // Act
        ReporteVentas reporte = servicio.generarReporte(
                fecha(11), fecha(12), VENTAS);

        // Assert
        assertAll(
                () -> assertEquals(new BigDecimal("0.00"), reporte.totalVentas()),
                () -> assertEquals(List.of(), reporte.productosMasVendidos()),
                () -> assertEquals("No hay ventas en ese período", reporte.mensaje())
        );
    }

    // HU-A4-CP3: el servicio comunica el error sin entregar un reporte.
    @Test
    void rechazaReporteConFechasInvertidas() {
        // Arrange
        LocalDate inicio = fecha(4);
        LocalDate fin = fecha(1);

        // Act
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> servicio.generarReporte(inicio, fin, VENTAS)
        );

        // Assert
        assertEquals("La fecha inicial no puede ser posterior a la fecha final.",
                error.getMessage());
    }

    // HU-A4-CP12: las tres combinaciones de fechas obligatorias.
    @Test
    void rechazaReporteCuandoFaltanFechas() {
        // Arrange
        LocalDate inicio = fecha(1);
        LocalDate fin = fecha(10);

        // Act y Assert
        assertAll(
                () -> assertEquals("La fecha inicial es obligatoria.",
                        assertThrows(IllegalArgumentException.class,
                                () -> servicio.generarReporte(null, fin, VENTAS))
                                .getMessage()),
                () -> assertEquals("La fecha final es obligatoria.",
                        assertThrows(IllegalArgumentException.class,
                                () -> servicio.generarReporte(inicio, null, VENTAS))
                                .getMessage()),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> servicio.generarReporte(null, null, VENTAS))
        );
    }
    
    // HU-A4-CP13: desempate en el quinto puesto del ranking.
    @Test
    void desempataEnQuintoPuestoYExcluyeProductoConMismasUnidades() {
        // Arrange
        LocalDate inicio = fecha(1);
        LocalDate fin = fecha(10);

        List<ProductoVendido> rankingEsperado = List.of(
                new ProductoVendido("CAF-01", "Café molido", 7),
                new ProductoVendido("CAF-02", "Café frío", 5),
                new ProductoVendido("TE-01", "Té verde", 5),
                new ProductoVendido("CHO-01", "Chocolate", 3),
                new ProductoVendido("GAL-01", "Galleta", 2)
        );

        // Act
        ReporteVentas reporte = servicio.generarReporte(inicio, fin, VENTAS);

        // Assert
        assertAll(
                () -> assertEquals(new BigDecimal("44.10"), reporte.totalVentas()),
                () -> assertEquals(5, reporte.productosMasVendidos().size()),
                () -> assertEquals(rankingEsperado, reporte.productosMasVendidos()),
                () -> assertEquals(
                        new ProductoVendido("GAL-01", "Galleta", 2),
                        reporte.productosMasVendidos().get(4)),
                () -> assertFalse(reporte.productosMasVendidos().contains(
                        new ProductoVendido("PAN-01", "Pan integral", 2)))
        );
    }

    private static VentaRegistrada venta(long numero, int dia, String codigo,
            String nombre, int cantidad, String total) {
        return new VentaRegistrada(numero, fecha(dia), codigo, nombre,
                cantidad, new BigDecimal(total));
    }

    private static LocalDate fecha(int dia) {
        return LocalDate.of(2026, 12, dia);
    }
}
