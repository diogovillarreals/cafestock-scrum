
package ec.edu.epn.cafestock.ventas;

import ec.edu.epn.cafestock.modelo.VentaRegistrada;
import ec.edu.epn.cafestock.persistencia.GestorInventarioArchivo;
import ec.edu.epn.cafestock.validacion.ValidadorFechasConsulta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CalculadoraVentas {

    private CalculadoraVentas() {
    }

    public static BigDecimal calcularTotalVentas(
            LocalDate fechaInicial, LocalDate fechaFinal) {

        ValidadorFechasConsulta.validar(fechaInicial, fechaFinal);

        List<VentaRegistrada> ventas =
                new GestorInventarioArchivo().cargarVentas();

        return sumarImportesEnRango(fechaInicial, fechaFinal, ventas);
    }

    public static BigDecimal calcularTotalVentas(
            LocalDate fechaInicial,
            LocalDate fechaFinal,
            List<VentaRegistrada> ventas) {

        ValidadorFechasConsulta.validar(fechaInicial, fechaFinal);

        return sumarImportesEnRango(fechaInicial, fechaFinal, ventas);
    }

    private static BigDecimal sumarImportesEnRango(
            LocalDate fechaInicial,
            LocalDate fechaFinal,
            List<VentaRegistrada> ventas) {

        BigDecimal total = new BigDecimal("0.00");

        for (VentaRegistrada venta : ventas) {

            if (estaDentroDelRango(
                    venta.fechaVenta(), fechaInicial, fechaFinal)) {

                total = total.add(venta.total());
            }
        }

        return total;
    }

    private static boolean estaDentroDelRango(
            LocalDate fechaVenta,
            LocalDate fechaInicial,
            LocalDate fechaFinal) {

        return !fechaVenta.isBefore(fechaInicial)
                && !fechaVenta.isAfter(fechaFinal);
    }
}
