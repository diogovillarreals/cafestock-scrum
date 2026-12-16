/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.epn.cafestock.servicio;

import ec.edu.epn.cafestock.modelo.ReporteVentas;
import ec.edu.epn.cafestock.modelo.VentaRegistrada;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 *
 * @author Dell G15
 */
class ServicioReporteVentasTest {
    private static final int DIA_INICIO_SIN_VENTAS = 11;
    private static final int DIA_FIN_SIN_VENTAS = 12;
    private static final String MENSAJE_SIN_VENTAS = "No hay ventas en ese período";
    
    private final ServicioReporteVentas servicio =
            new ServicioReporteVentas();

    // Datos de referencia del proyecto.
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

    @Test
    void devuelveTotalCeroCuandoNoHayVentasEnElPeriodo() {

        ReporteVentas resultado = consultarPeriodoSinVentas();

        assertEquals(
                new BigDecimal("0.00"),
                resultado != null ? resultado.totalVentas() : null
        );
    }

    @Test
    void devuelveRankingVacioCuandoNoHayVentasEnElPeriodo() {

        ReporteVentas resultado = consultarPeriodoSinVentas();

        assertEquals(
                List.of(),
                resultado != null ? resultado.productosMasVendidos() : null
        );
    }

    @Test
    void muestraMensajeCuandoNoHayVentasEnElPeriodo() {

        ReporteVentas resultado = consultarPeriodoSinVentas();

        assertEquals(
                MENSAJE_SIN_VENTAS,
                resultado != null ? resultado.mensaje() : null
        );
    }

    private ReporteVentas consultarPeriodoSinVentas() {
        return servicio.generarReporte(
                fecha(DIA_INICIO_SIN_VENTAS),
                fecha(DIA_FIN_SIN_VENTAS),
                VENTAS
        );
    }

    private static VentaRegistrada venta(
            long numero,
            int dia,
            String codigo,
            String nombre,
            int cantidad,
            String total) {

        return new VentaRegistrada(
                numero,
                fecha(dia),
                codigo,
                nombre,
                cantidad,
                new BigDecimal(total)
        );
    }

    private static LocalDate fecha(int dia) {
        return LocalDate.of(2026, 12, dia);
    }
}