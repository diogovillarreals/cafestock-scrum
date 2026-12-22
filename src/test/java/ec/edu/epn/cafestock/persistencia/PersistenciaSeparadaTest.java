/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.epn.cafestock.persistencia;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.epn.cafestock.modelo.Producto;
import ec.edu.epn.cafestock.modelo.VentaRegistrada;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
/**
 *
 * @author pablo.vizuete
 */
public class PersistenciaSeparadaTest {
    @TempDir
    Path tempDir;

    @Test
    void migraCsvMixtoAProductosYVentasSeparados() throws IOException {
        Path productosCsv = tempDir.resolve("productos.csv");
        Path ventasCsv = tempDir.resolve("ventas.csv");

        String contenidoMixto = """
                CAF-001,Cafe Especial,1.5,10,2
                CAF-002,Cafe Americano,2,5,1
                TE-003,Te verde,1.25,5,1
                PAN-004,Pan Integral,0.80,7,1
                VENTA,1,2026-11-15,TE-003,Te verde,2,2.50
                VENTA,2,2026-11-11,TE-003,Te verde,3,3.75
                """;
        Files.writeString(productosCsv, contenidoMixto, StandardCharsets.UTF_8);

        GestorInventarioArchivo gestor = new GestorInventarioArchivo(productosCsv);
        List<Producto> productos = gestor.cargar();
        List<VentaRegistrada> ventas = gestor.cargarVentas();

        // Al reabrir debe seguir igual y con archivos separados en disco
        assertTrue(Files.exists(ventasCsv), "Debe crearse ventas.csv");
        assertEquals(4, Files.readAllLines(productosCsv, StandardCharsets.UTF_8).size());
        assertEquals(2, Files.readAllLines(ventasCsv, StandardCharsets.UTF_8).size());
        assertEquals(4, productos.size());
        assertEquals(2, ventas.size());

        Producto teVerde = productos.stream()
                .filter(p -> p.getCodigo().equals("TE-003"))
                .findFirst()
                .orElseThrow();
        assertEquals(5, teVerde.getStockActual());
    }
}
