/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ec.edu.epn.cafestock.vista;

import ec.edu.epn.cafestock.modelo.ProductoVendido;
import ec.edu.epn.cafestock.modelo.ReporteVentas;
import ec.edu.epn.cafestock.modelo.VentaRegistrada;
import ec.edu.epn.cafestock.persistencia.GestorInventarioArchivo.PersistenciaInventarioException;
import ec.edu.epn.cafestock.servicio.ServicioReporteVentas;
import ec.edu.epn.cafestock.validacion.ValidadorFechasConsulta;
import java.text.NumberFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import javax.swing.JFormattedTextField;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author diogo
 */
public class PanelReporteVentas extends javax.swing.JPanel {

    /**
     * Creates new form PanelReporteVentas
     */
    public PanelReporteVentas() {
        initComponents();
    }

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final String TEXTO_TOTAL = "Total de ventas (USD): ";

    public PanelReporteVentas(ServicioReporteVentas servicio,
            Supplier<List<VentaRegistrada>> proveedorVentas) {
        this();

        configurarFecha(spnFechaInicial);
        configurarFecha(spnFechaFinal);
        btnConsultar.addActionListener(e -> consultar(servicio, proveedorVentas));
        btnLimpiar.addActionListener(e -> limpiarConsulta());
    }

    private void configurarFecha(JSpinner spinner) {
        JSpinner.DateEditor editor = (JSpinner.DateEditor) spinner.getEditor();
        editor.getFormat().setLenient(false);
        // Conserva el texto incorrecto hasta que Consultar pueda validarlo.
        editor.getTextField().setFocusLostBehavior(JFormattedTextField.PERSIST);
    }

    private LocalDate leerFecha(JSpinner spinner, String campo) {
        JSpinner.DateEditor editor = (JSpinner.DateEditor) spinner.getEditor();
        String texto = editor.getTextField().getText();

        if (texto.isBlank()) {
            throw new IllegalArgumentException("La fecha " + campo + " es obligatoria.");
        }

        try {
            LocalDate.parse(texto, FORMATO_FECHA);
            spinner.commitEdit();
            Date fecha = (Date) spinner.getValue();
            return fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        } catch (DateTimeParseException | ParseException error) {
            throw new IllegalArgumentException(
                    "La fecha " + campo + " no es válida. Usa dd/MM/yyyy.");
        }
    }

    private void consultar(ServicioReporteVentas servicio,
            Supplier<List<VentaRegistrada>> proveedorVentas) {
        limpiarResultados();

        try {
            LocalDate inicio = leerFecha(spnFechaInicial, "inicial");
            LocalDate fin = leerFecha(spnFechaFinal, "final");

            // Reutiliza las reglas existentes antes de acceder al archivo.
            ValidadorFechasConsulta.validar(inicio, fin);
            List<VentaRegistrada> ventas = proveedorVentas.get();
            ReporteVentas reporte = servicio.generarReporte(inicio, fin, ventas);

            mostrarReporte(reporte);

            if (!reporte.mensaje().isEmpty()) {
                mostrarMensaje(reporte.mensaje(), JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IllegalArgumentException error) {
            mostrarMensaje(error.getMessage(), JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaInventarioException error) {
            mostrarMensaje("No se pudieron cargar las ventas.\n" + error.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarReporte(ReporteVentas reporte) {
        NumberFormat formato = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-EC"));
        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);
        lblTotalVenta.setText(TEXTO_TOTAL + formato.format(reporte.totalVentas()));

        DefaultTableModel modelo = (DefaultTableModel) tblProductosMasVendidos.getModel();
        for (ProductoVendido producto : reporte.productosMasVendidos()) {
            modelo.addRow(new Object[]{
                producto.codigoProducto(), producto.nombreProducto(), producto.unidadesVendidas()
            });
        }
    }

    private void limpiarConsulta() {
        Date hoy = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        restablecerFecha(spnFechaInicial, hoy);
        restablecerFecha(spnFechaFinal, hoy);
        limpiarResultados();
    }

    private void restablecerFecha(JSpinner spinner, Date fecha) {
        spinner.setValue(fecha);
        JSpinner.DateEditor editor = (JSpinner.DateEditor) spinner.getEditor();
        editor.getTextField().setValue(fecha);
    }

    private void limpiarResultados() {
        lblTotalVenta.setText(TEXTO_TOTAL + "-");
        DefaultTableModel modelo = (DefaultTableModel) tblProductosMasVendidos.getModel();
        modelo.setRowCount(0);
    }

    void mostrarMensaje(String mensaje, int tipo) {
        JOptionPane.showMessageDialog(this, mensaje, "Reporte de ventas", tipo);
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        lblEncabezado = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        lblFechaInicial = new javax.swing.JLabel();
        lblFechaFinal = new javax.swing.JLabel();
        btnConsultar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        lblProductosMasVendidos = new javax.swing.JLabel();
        spnFechaFinal = new javax.swing.JSpinner();
        lblTotalVenta = new javax.swing.JLabel();
        spnFechaInicial = new javax.swing.JSpinner();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblProductosMasVendidos = new javax.swing.JTable();

        jPanel1.setBackground(new java.awt.Color(250, 248, 245));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(232, 223, 216), 1, true));
        jPanel2.setPreferredSize(new java.awt.Dimension(600, 460));

        lblEncabezado.setBackground(new java.awt.Color(252, 236, 228));
        lblEncabezado.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblEncabezado.setForeground(new java.awt.Color(84, 53, 28));
        lblEncabezado.setText("• CaféStock • Reportes");
        lblEncabezado.setOpaque(true);

        jSeparator1.setForeground(new java.awt.Color(242, 236, 231));

        lblTitulo.setFont(new java.awt.Font("SansSerif", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(35, 23, 16));
        lblTitulo.setText("Reporte de ventas");

        lblSubtitulo.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(153, 153, 153));
        lblSubtitulo.setText("Selecciona el período que deseas consultar.");

        lblFechaInicial.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblFechaInicial.setForeground(new java.awt.Color(84, 53, 28));
        lblFechaInicial.setText("Fecha inicial (dd/MM/yyyy)");

        lblFechaFinal.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblFechaFinal.setForeground(new java.awt.Color(84, 53, 28));
        lblFechaFinal.setText("Fecha final (dd/MM/yyyy)");

        btnConsultar.setBackground(new java.awt.Color(238, 218, 201));
        btnConsultar.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        btnConsultar.setForeground(new java.awt.Color(35, 23, 16));
        btnConsultar.setText("Consultar");
        btnConsultar.setOpaque(true);

        btnLimpiar.setBackground(new java.awt.Color(238, 218, 201));
        btnLimpiar.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        btnLimpiar.setForeground(new java.awt.Color(35, 23, 16));
        btnLimpiar.setText("Limpiar");

        lblProductosMasVendidos.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblProductosMasVendidos.setForeground(new java.awt.Color(84, 53, 28));
        lblProductosMasVendidos.setText("Productos más vendidos");

        spnFechaFinal.setModel(new javax.swing.SpinnerDateModel());
        spnFechaFinal.setEditor(new javax.swing.JSpinner.DateEditor(spnFechaFinal, "dd/MM/yyyy"));

        lblTotalVenta.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N
        lblTotalVenta.setForeground(new java.awt.Color(84, 53, 28));
        lblTotalVenta.setText("Total de ventas (USD): —");

        spnFechaInicial.setModel(new javax.swing.SpinnerDateModel());
        spnFechaInicial.setEditor(new javax.swing.JSpinner.DateEditor(spnFechaInicial, "dd/MM/yyyy"));

        tblProductosMasVendidos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Producto", "Unidades vendidas"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.Integer.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblProductosMasVendidos);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 576, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(lblFechaInicial)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(lblFechaFinal)
                                .addGap(104, 104, 104))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(lblTotalVenta)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(btnLimpiar)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(btnConsultar))
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(spnFechaInicial, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(79, 79, 79)
                                        .addComponent(spnFechaFinal, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(6, 6, 6))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblProductosMasVendidos)
                                    .addComponent(lblEncabezado)
                                    .addComponent(lblTitulo)
                                    .addComponent(lblSubtitulo)
                                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 549, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblEncabezado)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTitulo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSubtitulo)
                .addGap(16, 16, 16)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFechaInicial)
                    .addComponent(lblFechaFinal))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(spnFechaFinal, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spnFechaInicial, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTotalVenta)
                    .addComponent(btnConsultar, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(35, 35, 35)
                .addComponent(lblProductosMasVendidos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(22, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(68, 68, 68)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(76, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(40, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnConsultar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblEncabezado;
    private javax.swing.JLabel lblFechaFinal;
    private javax.swing.JLabel lblFechaInicial;
    private javax.swing.JLabel lblProductosMasVendidos;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTotalVenta;
    private javax.swing.JSpinner spnFechaFinal;
    private javax.swing.JSpinner spnFechaInicial;
    private javax.swing.JTable tblProductosMasVendidos;
    // End of variables declaration//GEN-END:variables
}
