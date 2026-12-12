/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.epn.cafestock.servicio;

import ec.edu.epn.cafestock.modelo.VentaRegistrada;
import ec.edu.epn.cafestock.ventas.CalculadoraVentas;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 *
 * @author pablo.vizuete
 */
public class CalculadoraVentasPorFechaTest {

    private static final LocalDate FECHA_REFERENCIA = LocalDate.of(2026, 12, 10);

    // Ventas de referencia de los casos HU-A4 (documento de contexto, página 7).
    private static final List<VentaRegistrada> VENTAS = List.of(
            venta(1, 1, "CAF-01", "Café molido", 3, "6.00"),
            venta(2, 3, "CAF-02", "Café frío", 3, "9.00"),
            venta(3, 4, "CAF-01", "Café molido", 4, "8.00"),
            venta(4, 5, "TE-01", "Té verde", 5, "5.00"),
            venta(5, 6, "PAN-01", "Pan integral", 2, "1.60"),
            venta(6, 7, "CHO-01", "Chocolate", 3, "7.50"),
            venta(7, 8, "GAL-01", "Galleta", 1, "0.50"),
            venta(8, 10, "CAF-02", "Café frío", 2, "6.00")
    );

    private static VentaRegistrada venta(long numero, int dia, String codigo,
            String nombre, int cantidad, String total) {
        return new VentaRegistrada(numero, LocalDate.of(2026, 12, dia), codigo,
                nombre, cantidad, new BigDecimal(total));
    }

    @Test
    void sumaVentasConFechaInicialMenorQueLaFinal() {
        LocalDate inicial = LocalDate.of(2026, 12, 1);
        LocalDate finalConsulta = LocalDate.of(2026, 12, 4);

        BigDecimal total = CalculadoraVentas.calcularTotalVentas(inicial, finalConsulta, VENTAS);

        assertEquals(
                new BigDecimal("23.00"),
                total
        );
    }

    @Test
    void sumaVentasConFechasIguales() {
        LocalDate fecha = LocalDate.of(2026, 12, 3);

        BigDecimal total = CalculadoraVentas.calcularTotalVentas(fecha, fecha, VENTAS);

        assertEquals(
                new BigDecimal("9.00"),
                total
        );
    }

    @Test
    void sumaVentasConUnDiaDeDiferencia() {
        LocalDate inicial = LocalDate.of(2026, 12, 3);
        LocalDate finalConsulta = LocalDate.of(2026, 12, 4);

        BigDecimal total = CalculadoraVentas.calcularTotalVentas(inicial, finalConsulta, VENTAS);

        assertEquals(
                new BigDecimal("17.00"),
                total
        );
    }

    @Test
    void aceptaFechaFinalPosteriorALaFechaDeReferencia() {
        LocalDate inicial = FECHA_REFERENCIA;
        LocalDate finalConsulta = LocalDate.of(2026, 12, 12);

        BigDecimal total = CalculadoraVentas.calcularTotalVentas(inicial, finalConsulta, VENTAS);

        assertEquals(
                new BigDecimal("6.00"),
                total
        );
    }

    @Test
    void incluyeVentasEnLaFechaDeReferencia() {
        LocalDate inicial = LocalDate.of(2026, 12, 8);
        LocalDate finalConsulta = FECHA_REFERENCIA;

        BigDecimal total = CalculadoraVentas.calcularTotalVentas(inicial, finalConsulta, VENTAS);

        assertEquals(
                new BigDecimal("6.50"),
                total
        );
    }
}
