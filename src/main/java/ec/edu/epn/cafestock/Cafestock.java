package ec.edu.epn.cafestock;

import ec.edu.epn.cafestock.modelo.Producto;
import ec.edu.epn.cafestock.persistencia.GestorInventarioArchivo;
import ec.edu.epn.cafestock.persistencia.GestorInventarioArchivo.PersistenciaInventarioException;
import ec.edu.epn.cafestock.servicio.ServicioProductos;
import ec.edu.epn.cafestock.servicio.ServicioReporteVentas;
import ec.edu.epn.cafestock.servicio.ServicioReposicion;
import ec.edu.epn.cafestock.vista.PanelProductos;
import ec.edu.epn.cafestock.vista.PanelRegistroProducto;
import ec.edu.epn.cafestock.vista.PanelRegistroVenta;
import ec.edu.epn.cafestock.vista.PanelReporteVentas;
import ec.edu.epn.cafestock.vista.PanelSugerenciaReposicion;
import ec.edu.epn.cafestock.vista.VentanaPrincipal;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Cafestock {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Cafestock::iniciarAplicacion);
    }

    private static void iniciarAplicacion() {
        GestorInventarioArchivo repositorio =
                new GestorInventarioArchivo();

        ServicioProductos servicio =
                new ServicioProductos(repositorio);

        PanelProductos panelProductos = new PanelProductos();

        try {
            repositorio.migrarIdentificadores();
            panelProductos.mostrarProductos(
                    servicio.listarProductos()
            );
        } catch (PersistenciaInventarioException error) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo cargar el inventario.\n"
                            + error.getMessage(),
                    "Error de apertura",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        panelProductos.setAlGuardarEdicion(productoEditado -> {
            List<Producto> productosActualizados;

            try {
                productosActualizados =
                        servicio.actualizarProducto(productoEditado);
            } catch (PersistenciaInventarioException error) {
                throw new IllegalStateException(
                        "No se pudieron guardar los cambios del producto.\n"
                                + error.getMessage(),
                        error
                );
            }

            panelProductos.mostrarProductos(
                    productosActualizados
            );
        });

        PanelRegistroProducto panelRegistro =
                new PanelRegistroProducto(servicio::siguienteId, producto -> {

                    List<Producto> productosActualizados;

                    try {
                        productosActualizados =
                                servicio.registrarProducto(producto);

                    } catch (PersistenciaInventarioException error) {
                        throw new IllegalStateException(
                                "No se pudo guardar el producto.\n"
                                        + error.getMessage(),
                                error
                        );
                    }

                    panelProductos.mostrarProductos(
                            productosActualizados
                    );
                });

        PanelRegistroVenta panelRegistroVenta
                = new PanelRegistroVenta(servicio, venta -> {

                    List<Producto> productosActualizados
                            = servicio.registrarVenta(venta);

                    panelProductos.mostrarProductos(productosActualizados);
                });

        PanelReporteVentas panelReporte = new PanelReporteVentas(
                new ServicioReporteVentas(), repositorio::cargarVentas);

        ServicioReposicion servicioReposicion = new ServicioReposicion();
        PanelSugerenciaReposicion panelReposicion = new PanelSugerenciaReposicion();

        panelReposicion.setAlCalcular(dias -> servicioReposicion.generarSugerencias(
                servicio.listarProductos(),
                repositorio.cargarVentas(),
                dias,
                LocalDate.now()
        ));

        VentanaPrincipal ventana = new VentanaPrincipal(
                panelRegistro,
                panelRegistroVenta,
                panelReporte,
                panelReposicion,
                panelProductos
        );
        
        ventana.setVisible(true);
    }
}