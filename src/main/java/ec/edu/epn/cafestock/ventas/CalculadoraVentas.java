/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.epn.cafestock.ventas;

import ec.edu.epn.cafestock.modelo.VentaRegistrada;
import ec.edu.epn.cafestock.persistencia.GestorInventarioArchivo;
import ec.edu.epn.cafestock.validacion.ValidadorFechasConsulta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author pablo.vizuete
 */
public class CalculadoraVentas {
    private CalculadoraVentas() {
    }

    public static BigDecimal calcularTotalVentas(LocalDate fechaInicial, LocalDate fechaFinal) {
        ValidadorFechasConsulta.validar(fechaInicial, fechaFinal);
        List<VentaRegistrada> ventas = new GestorInventarioArchivo().cargarVentas();
        return sumarVentas(fechaInicial, fechaFinal, ventas);
    }

    public static BigDecimal calcularTotalVentas(LocalDate fechaInicial, LocalDate fechaFinal,
            List<VentaRegistrada> ventas) {
        ValidadorFechasConsulta.validar(fechaInicial, fechaFinal);
        return sumarVentas(fechaInicial, fechaFinal, ventas);
    }

    private static BigDecimal sumarVentas(LocalDate fechaInicial, LocalDate fechaFinal,
            List<VentaRegistrada> ventas) {
        BigDecimal total = new BigDecimal("0.00");

        for (VentaRegistrada venta : ventas) {
            LocalDate fechaVenta = venta.fechaVenta();
            if (!fechaVenta.isBefore(fechaInicial) && !fechaVenta.isAfter(fechaFinal)) {
                total = total.add(venta.total());
            }
        }

        return total;
    }
}
