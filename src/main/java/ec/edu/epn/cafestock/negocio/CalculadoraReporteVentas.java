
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

        // Almacenar los productos y sus unidades vendidas.
        Map<String, ProductoVendido> productos = new HashMap<>();

        // Recorrer las ventas registradas.
        for (VentaRegistrada venta : ventas) {

            // Comprobar que la venta esté dentro del rango de fechas.
            if (!venta.fechaVenta().isBefore(inicio)
                    && !venta.fechaVenta().isAfter(fin)) {

                String codigo = venta.codigoProducto();

                ProductoVendido productoActual = productos.get(codigo);

                int unidades = venta.cantidad();

                // Acumular las unidades si el producto ya existe.
                if (productoActual != null) {
                    unidades += productoActual.unidadesVendidas();
                }

                // Guardar el producto actualizado.
                productos.put(codigo,
                        new ProductoVendido(
                                codigo,
                                venta.nombreProducto(),
                                unidades
                        ));
            }
        }

        // Ordenar por unidades descendentes y nombre ascendente.
        return productos.values().stream()
                .sorted(
                        Comparator.comparingInt(
                                ProductoVendido::unidadesVendidas
                        ).reversed()
                        .thenComparing(ProductoVendido::nombreProducto)
                )
                .limit(5)
                .toList();
    }
}
