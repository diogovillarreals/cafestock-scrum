package ec.edu.epn.cafestock.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Insets;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.plaf.basic.BasicTabbedPaneUI;

public class VentanaPrincipal extends JFrame {

    public VentanaPrincipal(
            PanelRegistroProducto panelRegistro,
            PanelRegistroVenta panelRegistroVenta,
            PanelReporteVentas panelReporte,
            PanelSugerenciaReposicion panelReposicion,
            PanelProductos panelProductos) {

        super("CaféStock - Inventario");

        Color crema = new Color(250, 248, 245);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setBackground(crema);
        pestanas.setForeground(new Color(54, 35, 28));
        pestanas.setFont(pestanas.getFont().deriveFont(14f));
        pestanas.setUI(new BasicTabbedPaneUI() {
            @Override
            protected Insets getTabInsets(int ubicacion, int indice) {
                return new Insets(7, 16, 7, 16);
            }

            @Override
            protected void paintTabBackground(Graphics g, int ubicacion, int indice,
                    int x, int y, int ancho, int alto, boolean activa) {
                g.setColor(activa ? crema : new Color(235, 231, 228));
                g.fillRect(x, y, ancho, alto);
                if (activa) {
                    g.setColor(new Color(145, 79, 29));
                    g.fillRect(x + 1, y + 1, ancho - 2, 3);
                }
            }
        });

        JScrollPane registroProducto = crearPestana(panelRegistro, crema);
        JScrollPane registroVenta = crearPestana(panelRegistroVenta, crema);
        pestanas.addTab("Registrar producto", registroProducto);
        pestanas.addTab("Registrar venta", registroVenta);
        pestanas.addTab("Reporte de ventas", crearPestana(panelReporte, crema));
        pestanas.addTab("Sugerencia de reposición", crearPestana(panelReposicion, crema));
        pestanas.addChangeListener(e -> {
            if (pestanas.getSelectedComponent() == registroProducto) {
                panelRegistro.actualizarId();
            } else if (pestanas.getSelectedComponent() == registroVenta) {
                panelRegistroVenta.refrescarProductos();
            }
        });

        JSplitPane division = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                pestanas,
                panelProductos
        );

        division.setBorder(null);
        division.setBackground(crema);
        division.setDividerSize(8);
        division.setContinuousLayout(true);

        // El formulario conserva su ancho y la tabla recibe
        // el espacio adicional al ampliar la ventana.
        division.setResizeWeight(0.0);

        division.setDividerLocation(pestanas.getPreferredSize().width + 20);

        add(division, BorderLayout.CENTER);

        setSize(1200, 700);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    private static JScrollPane crearPestana(JPanel formulario, Color fondo) {
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(fondo);
        contenedor.add(formulario, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(contenedor);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(fondo);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }
}
