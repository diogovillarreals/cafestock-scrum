package ec.edu.epn.cafestock.vista;

import ec.edu.epn.cafestock.modelo.SugerenciaReposicion;
import java.awt.Component;
import java.awt.Container;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("HU-A5 - Interfaz de sugerencia de reposición")
class PanelSugerenciaReposicionTest {

    // CP7 y CP8: el panel entrega los días permitidos a la función de consulta.
    @ParameterizedTest
    @ValueSource(ints = {1, 30})
    void aceptaLimitesYMuestraSugerencias(int dias) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            PanelPrueba panel = new PanelPrueba();
            AtomicInteger diasRecibidos = new AtomicInteger();
            panel.setAlCalcular(valor -> {
                diasRecibidos.set(valor);
                return List.of(
                        new SugerenciaReposicion("CAF-01", "Café", 0, 1.0, dias),
                        new SugerenciaReposicion("TE-01", "Té", 8, 0.0, 0));
            });

            campo(panel).setText(Integer.toString(dias));
            boton(panel, "Calcular sugerencia").doClick();

            assertEquals(dias, diasRecibidos.get());
            JTable tabla = tabla(panel);
            assertEquals(2, tabla.getRowCount());
            assertEquals("CAF-01", tabla.getValueAt(0, 0));
            assertEquals("Café", tabla.getValueAt(0, 1));
            assertEquals(0, tabla.getValueAt(0, 2));
            assertEquals(1.0, tabla.getValueAt(0, 3));
            assertEquals(dias, tabla.getValueAt(0, 4));
            assertEquals(0, tabla.getValueAt(1, 4));
            assertFalse(tabla.isCellEditable(0, 4));
            assertNull(panel.mensaje);
        });
    }

    // CP9, CP10, CP11, CP12 y CP13: no consultar con entradas inválidas.
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "CP9, 0, entre 1 y 30",
        "CP10, 31, entre 1 y 30",
        "CP11, -2, entre 1 y 30",
        "CP12, '', Completa el campo",
        "CP13, abc, número entero"
    })
    void rechazaEntradaInvalida(String caso, String entrada, String aviso) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            PanelPrueba panel = new PanelPrueba();
            AtomicInteger consultas = new AtomicInteger();
            panel.setAlCalcular(dias -> {
                consultas.incrementAndGet();
                return List.of(new SugerenciaReposicion("CAF-01", "Café", 0, 1.0, dias));
            });

            // Una consulta válida previa permite comprobar que no quedan resultados obsoletos.
            campo(panel).setText("1");
            boton(panel, "Calcular sugerencia").doClick();
            assertEquals(1, tabla(panel).getRowCount());

            campo(panel).setText(entrada);
            boton(panel, "Calcular sugerencia").doClick();

            assertEquals(1, consultas.get(), caso);
            assertEquals(0, tabla(panel).getRowCount(), caso);
            assertEquals(JOptionPane.WARNING_MESSAGE, panel.tipoMensaje, caso);
            assertTrue(panel.mensaje.contains(aviso), caso);
        });
    }

    @Test
    void limpiaCampoYTablaSinConsultar() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            PanelPrueba panel = new PanelPrueba();
            AtomicInteger consultas = new AtomicInteger();
            panel.setAlCalcular(dias -> {
                consultas.incrementAndGet();
                return List.of(new SugerenciaReposicion("CAF-01", "Café", 0, 1.0, dias));
            });
            campo(panel).setText("5");
            boton(panel, "Calcular sugerencia").doClick();

            boton(panel, "Limpiar").doClick();

            assertEquals("", campo(panel).getText());
            assertEquals(0, tabla(panel).getRowCount());
            assertEquals(1, consultas.get());
        });
    }

    @Test
    void informaCuandoNoHayProductos() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            PanelPrueba panel = new PanelPrueba();
            panel.setAlCalcular(dias -> List.of());
            campo(panel).setText("5");
            boton(panel, "Calcular sugerencia").doClick();

            assertEquals(0, tabla(panel).getRowCount());
            assertEquals("No hay productos registrados.", panel.mensaje);
            assertEquals(JOptionPane.INFORMATION_MESSAGE, panel.tipoMensaje);
        });
    }

    private static JTextField campo(Container panel) {
        return buscar(panel, JTextField.class, c -> true);
    }

    private static JButton boton(Container panel, String texto) {
        return buscar(panel, JButton.class, b -> texto.equals(b.getText()));
    }

    private static JTable tabla(Container panel) {
        return buscar(panel, JTable.class, t -> true);
    }

    private static <T extends Component> T buscar(
            Container contenedor, Class<T> tipo, Predicate<T> filtro) {
        for (Component componente : contenedor.getComponents()) {
            if (tipo.isInstance(componente) && filtro.test(tipo.cast(componente))) {
                return tipo.cast(componente);
            }
            if (componente instanceof Container hijo) {
                T encontrado = buscar(hijo, tipo, filtro);
                if (encontrado != null) {
                    return encontrado;
                }
            }
        }
        return null;
    }

    // Evita cuadros de diálogo reales; comprueba el mensaje solicitado por la vista.
    private static class PanelPrueba extends PanelSugerenciaReposicion {
        String mensaje;
        int tipoMensaje;

        @Override
        void mostrarMensaje(String mensaje, int tipo) {
            this.mensaje = mensaje;
            this.tipoMensaje = tipo;
        }
    }
}
