package ec.edu.epn.cafestock.negocio;

import ec.edu.epn.cafestock.modelo.VentaRegistrada;
import java.time.LocalDate;
import java.util.List;

public class CalculadoraVentasUltimos7Dias {

    public double calcularPromedioDiario(List<VentaRegistrada> ventas,
            String codigoProducto, LocalDate fechaReferencia) {

        LocalDate fechaInicial = fechaReferencia.minusDays(6);

        int totalUnidadesVendidas = 0;

        for (VentaRegistrada venta : ventas) {

            boolean mismoProducto
                    = venta.codigoProducto().equals(codigoProducto);

            boolean dentroDelPeriodo
                    = !venta.fechaVenta().isBefore(fechaInicial)
                    && !venta.fechaVenta().isAfter(fechaReferencia);

            if (mismoProducto && dentroDelPeriodo) {
                totalUnidadesVendidas += venta.cantidad();
            }
        }

        return totalUnidadesVendidas / 7.0;
    }
}
