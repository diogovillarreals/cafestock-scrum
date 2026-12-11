/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.epn.cafestock.servicio;

import ec.edu.epn.cafestock.ventas.CalculadoraVentas;
import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 *
 * @author pablo.vizuete
 */
public class CalculadoraVentasPorFechaTest {

    private static final LocalDate FECHA_REFERENCIA = LocalDate.of(2026, 12, 10);

    @Test
    void sumaVentasConFechaInicialMenorQueLaFinal() {
        LocalDate inicial = LocalDate.of(2026, 12, 1);
        LocalDate finalConsulta = LocalDate.of(2026, 12, 4);

        BigDecimal total = CalculadoraVentas.calcularTotalVentas(inicial, finalConsulta);

        assertEquals(
                new BigDecimal("23.00"),
                total
        );
    }

    @Test
    void sumaVentasConFechasIguales() {
        LocalDate fecha = LocalDate.of(2026, 12, 3);

        BigDecimal total = CalculadoraVentas.calcularTotalVentas(fecha, fecha);

        assertEquals(
                new BigDecimal("9.00"),
                total
        );
    }

    @Test
    void sumaVentasConUnDiaDeDiferencia() {
        LocalDate inicial = LocalDate.of(2026, 12, 3);
        LocalDate finalConsulta = LocalDate.of(2026, 12, 4);

        BigDecimal total = CalculadoraVentas.calcularTotalVentas(inicial, finalConsulta);

        assertEquals(
                new BigDecimal("17.00"),
                total
        );
    }

    @Test
    void aceptaFechaFinalPosteriorALaFechaDeReferencia() {
        LocalDate inicial = FECHA_REFERENCIA;
        LocalDate finalConsulta = LocalDate.of(2026, 12, 12);

        BigDecimal total = CalculadoraVentas.calcularTotalVentas(inicial, finalConsulta);

        assertEquals(
                new BigDecimal("6.00"),
                total
        );
    }

    @Test
    void incluyeVentasEnLaFechaDeReferencia() {
        LocalDate inicial = LocalDate.of(2026, 12, 8);
        LocalDate finalConsulta = FECHA_REFERENCIA;

        BigDecimal total = CalculadoraVentas.calcularTotalVentas(inicial, finalConsulta);

        assertEquals(
                new BigDecimal("6.50"),
                total
        );
    }
}
