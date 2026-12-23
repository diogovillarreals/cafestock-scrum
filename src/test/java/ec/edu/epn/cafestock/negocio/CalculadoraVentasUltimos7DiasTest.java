/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.epn.cafestock.negocio;

import ec.edu.epn.cafestock.modelo.VentaRegistrada;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 *
 * @author Dell G15
 */
@DisplayName("HU-A5 - Ventas de los últimos siete días")
class CalculadoraVentasUltimos7DiasTest {

    private final CalculadoraVentasUltimos7Dias calculadora
            = new CalculadoraVentasUltimos7Dias();
    private static final LocalDate HOY = LocalDate.of(2026, 12, 10);
    private static final String CODIGO_PRODUCTO = "CAF-01";

    // HU-A5-CP2
    @Test
    @DisplayName("CP2 - Considerar únicamente los últimos siete días")
    void consideraUnicamenteLasVentasDeLosUltimosSieteDias() {
        // Arrange: 70 unidades fuera del periodo y 1 por dia del 4 al 10.
        List<VentaRegistrada> ventas = List.of(
                venta(1, 3, 70),
                venta(2, 4, 1),
                venta(3, 5, 1),
                venta(4, 6, 1),
                venta(5, 7, 1),
                venta(6, 8, 1),
                venta(7, 9, 1),
                venta(8, 10, 1),
                // Controles adicionales: excluir ventas futuras y otros productos.
                venta(9, 11, 14),
                new VentaRegistrada(10, HOY, "TE-01", "Te verde",
                        21, BigDecimal.valueOf(21))
        );

        // Act
        double promedio = calculadora.calcularPromedioDiario(
                ventas, CODIGO_PRODUCTO, HOY);

        // Assert: 7 unidades / 7 dias = 1.
        assertEquals(1.0, promedio, 0.000001);
        assertEquals(3.0, calculadora.calcularPromedioDiario(
                ventas, "TE-01", HOY), 0.000001);
    }

    // HU-A5-CP3
    @Test
    @DisplayName("CP3 - Considerar los días sin ventas como cero")
    void consideraLosDiasSinVentasComoCero() {
        // Arrange: 7 unidades en un solo dia; los otros 6 dias sin ventas.
        List<VentaRegistrada> ventas = List.of(venta(1, 4, 7));

        // Act
        double promedio = calculadora.calcularPromedioDiario(
                ventas, CODIGO_PRODUCTO, HOY);

        // Assert: dividir entre 7 dias, no solo entre los dias con ventas.
        assertEquals(1.0, promedio, 0.000001);
    }

    private VentaRegistrada venta(long numero, int dia, int cantidad) {
        return new VentaRegistrada(numero, LocalDate.of(2026, 12, dia),
                CODIGO_PRODUCTO, "Cafe molido", cantidad,
                BigDecimal.valueOf(cantidad));
    }
}
