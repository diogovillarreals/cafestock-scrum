package ec.edu.epn.cafestock.negocio;

import ec.edu.epn.cafestock.modelo.ProductoVendido;
import ec.edu.epn.cafestock.modelo.VentaRegistrada;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CalculadoraReporteVentas {

    public List<ProductoVendido> obtenerTop5(
            List<VentaRegistrada> ventas,
            LocalDate inicio,
            LocalDate fin) {

        Map<String, ProductoVendido> productos = new HashMap<>();

        for (VentaRegistrada venta : ventas) {
            if (estaDentroDelRango(venta.fechaVenta(), inicio, fin)) {
                acumularUnidades(productos, venta);
            }
        }

        return productos.values().stream()
                .sorted(Comparator.comparingInt(ProductoVendido::unidadesVendidas)
                        .reversed()
                        .thenComparing(ProductoVendido::nombreProducto))
                .limit(5)
                .toList();
    }

    private boolean estaDentroDelRango(
            LocalDate fechaVenta,
            LocalDate inicio,
            LocalDate fin) {

        return !fechaVenta.isBefore(inicio)
                && !fechaVenta.isAfter(fin);
    }

    private void acumularUnidades(
            Map<String, ProductoVendido> productos,
            VentaRegistrada venta) {

        String codigo = venta.codigoProducto();
        ProductoVendido productoActual = productos.get(codigo);
        int unidades = venta.cantidad();

        if (productoActual != null) {
            unidades += productoActual.unidadesVendidas();
        }

        productos.put(codigo,
                new ProductoVendido(codigo, venta.nombreProducto(), unidades));
    }
}