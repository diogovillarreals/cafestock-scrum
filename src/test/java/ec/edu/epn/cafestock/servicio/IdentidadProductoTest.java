package ec.edu.epn.cafestock.servicio;

import ec.edu.epn.cafestock.modelo.Producto;
import ec.edu.epn.cafestock.persistencia.GestorInventarioArchivo;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.concurrent.Executors;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import ec.edu.epn.cafestock.vista.PanelRegistroProducto;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class IdentidadProductoTest {
    @TempDir Path carpeta;

    private ServicioProductos servicio() {
        return new ServicioProductos(new GestorInventarioArchivo(carpeta.resolve("productos.csv")));
    }

    private Producto producto(String id, String nombre) {
        return new Producto(id, nombre, BigDecimal.ONE, 10, 1);
    }

    @Test
    void asignaElIdAlGuardarYContinuaTrasReabrir() {
        var datos = new GestorInventarioArchivo(carpeta.resolve("productos.csv"));
        datos.guardar(List.of(producto("0012", "Té"), producto("0001", "Café")));
        assertEquals("0013", servicio().registrarProducto(producto("0999", "Pan")).get(2).getCodigo());
        assertEquals("0014", servicio().registrarProducto(producto("0013", "Leche")).get(3).getCodigo());
    }

    @Test
    void rechazaNombresEquivalentesSinGastarUnId() {
        var s = servicio();
        s.registrarProducto(producto("0001", "Café Americano"));
        assertThrows(IllegalArgumentException.class, () ->
                s.registrarProducto(producto("0002", "   CAFÉ   americano  ")));
        assertEquals("0002", s.registrarProducto(producto("0002", "Pan")).get(1).getCodigo());
    }

    @Test
    void permiteEditarElMismoNombrePeroNoElDeOtroProducto() {
        var s = servicio();
        s.registrarProducto(producto("0001", "Café"));
        s.registrarProducto(producto("0002", "Té verde"));
        assertEquals("0001", s.actualizarProducto(producto("0001", "CAFÉ")).get(0).getCodigo());
        assertThrows(IllegalArgumentException.class, () ->
                s.actualizarProducto(producto("0001", " té   VERDE ")));
        assertEquals("CAFÉ", s.listarProductos().get(0).getNombre());
    }

    @Test
    void migraProductosYVentasSinCambiarElHistorialAlReabrir() throws Exception {
        Path archivo = carpeta.resolve("productos.csv");
        Files.writeString(archivo, "CAF-01,Café,2.00,4,1\nTE-02,Té,1.50,2,1\n");
        Files.writeString(carpeta.resolve("ventas.csv"), "VENTA,8,2026-12-03,TE-02,Té original,2,3.00\n");
        var gestor = new GestorInventarioArchivo(archivo);
        gestor.migrarIdentificadores();
        gestor.migrarIdentificadores();
        assertEquals(List.of("0001", "0002"), gestor.cargar().stream().map(Producto::getCodigo).toList());
        var venta = gestor.cargarVentas().get(0);
        assertEquals("0002", venta.codigoProducto());
        assertEquals("Té original", venta.nombreProducto());
        assertEquals(8, venta.numero());
        assertEquals(new BigDecimal("3.00"), venta.total());
    }

    @Test
    void cancelaLaMigracionSiUnaVentaNoTieneProducto() throws Exception {
        Path archivo = carpeta.resolve("productos.csv");
        Path ventas = carpeta.resolve("ventas.csv");
        String inventario = "CAF-01,Café,2.00,4,1\n";
        String historial = "VENTA,1,2026-12-03,TE-02,Té,2,3.00\n";
        Files.writeString(archivo, inventario);
        Files.writeString(ventas, historial);
        var gestor = new GestorInventarioArchivo(archivo);
        assertThrows(GestorInventarioArchivo.PersistenciaInventarioException.class,
                gestor::migrarIdentificadores);
        assertEquals(inventario, Files.readString(archivo));
        assertEquals(historial, Files.readString(ventas));
    }

    @Test
    void dosRegistrosConLaMismaVistaPreviaRecibenIdsDistintos() throws Exception {
        var a = servicio();
        var b = servicio();
        String id = a.siguienteId();
        assertEquals("0001", id);
        assertEquals(id, b.siguienteId());
        var hilos = Executors.newFixedThreadPool(2);
        try {
            var uno = hilos.submit(() -> a.registrarProducto(producto(id, "Café")));
            var dos = hilos.submit(() -> b.registrarProducto(producto(id, "Pan")));
            uno.get();
            dos.get();
            assertEquals(List.of("0001", "0002"), a.listarProductos().stream().map(Producto::getCodigo).toList());
        } finally {
            hilos.shutdownNow();
        }
    }

    @Test
    void muestraIdBloqueadoYLoActualizaSoloTrasGuardar() throws Exception {
        var s = servicio();
        new GestorInventarioArchivo(carpeta.resolve("productos.csv"))
                .guardar(List.of(producto("0012", "Leche")));
        SwingUtilities.invokeAndWait(() -> {
            var panel = new PanelRegistroProducto(s::siguienteId, s::registrarProducto);
            var id = buscarId(panel);
            assertNotNull(id);
            assertFalse(id.isEditable());
            panel.limpiarCampos();
            assertEquals("0013", id.getText());
            s.registrarProducto(producto(id.getText(), "Pan"));
            panel.limpiarCampos();
            assertEquals("0014", id.getText());
        });
    }

    private JTextField buscarId(java.awt.Container padre) {
        for (var c : padre.getComponents()) {
            if (c instanceof JTextField campo && campo.getText().equals("0013")) {
                return campo;
            }
            if (c instanceof java.awt.Container hijo) {
                var encontrado = buscarId(hijo);
                if (encontrado != null) return encontrado;
            }
        }
        return null;
    }
}
