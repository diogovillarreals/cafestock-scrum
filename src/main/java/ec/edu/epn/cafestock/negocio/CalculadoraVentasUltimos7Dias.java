package ec.edu.epn.cafestock.negocio;

import ec.edu.epn.cafestock.modelo.VentaRegistrada;
import java.time.LocalDate;
import java.util.List;

public class CalculadoraVentasUltimos7Dias {

    private static final int DIAS_DEL_PERIODO = 7;
    
    public int calcularTotalVendido(List<VentaRegistrada> ventas,
            String codigoProducto, LocalDate fechaReferencia) {

        LocalDate fechaInicial = fechaReferencia.minusDays(
                DIAS_DEL_PERIODO - 1);

        int totalUnidadesVendidas = 0;

        for (VentaRegistrada venta : ventas) {

            boolean mismoProducto =
                    venta.codigoProducto().equals(codigoProducto);

            if (mismoProducto && estaDentroDelPeriodo(
                    venta.fechaVenta(), fechaInicial, fechaReferencia)) {

                totalUnidadesVendidas += venta.cantidad();
            }
        }

        return totalUnidadesVendidas;
    }

    public double calcularPromedioDiario(List<VentaRegistrada> ventas,
            String codigoProducto, LocalDate fechaReferencia) {

        LocalDate fechaInicial = fechaReferencia.minusDays(
                DIAS_DEL_PERIODO - 1);

        int totalUnidadesVendidas = 0;

        for (VentaRegistrada venta : ventas) {

            boolean mismoProducto =
                    venta.codigoProducto().equals(codigoProducto);

            if (mismoProducto && estaDentroDelPeriodo(
                    venta.fechaVenta(), fechaInicial, fechaReferencia)) {

                totalUnidadesVendidas += venta.cantidad();
            }
        }

        return (double) totalUnidadesVendidas / DIAS_DEL_PERIODO;
    }

    private boolean estaDentroDelPeriodo(LocalDate fechaVenta,
            LocalDate fechaInicial, LocalDate fechaFinal) {

        return !fechaVenta.isBefore(fechaInicial)
                && !fechaVenta.isAfter(fechaFinal);
    }
}