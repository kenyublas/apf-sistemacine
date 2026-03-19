package com.cine.view;

import javax.swing.*;
import java.awt.*;

/**
 * Vista principal para generar reportes del sistema
 */
public class ReportesView extends JFrame {
    private JComboBox<String> cmbTipoReporte;
    private JButton btnGenerar;
    private JButton btnExportar;
    private JButton btnVolver;
    private JTextArea txtResultado;
    private JPanel panelFechas;

    public ReportesView() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Sistema de Reportes - Cine System");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(createTopPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // Selector de tipo de reporte
        topPanel.add(new JLabel("Tipo de Reporte:"));
        cmbTipoReporte = new JComboBox<>(new String[]{
                "Ventas por Período",
                "Películas Más Populares",
                "Ocupación de Salas",
                "Clientes Más Activos",
                "Ingresos por Fecha"
        });
        topPanel.add(cmbTipoReporte);

        // Panel de fechas (inicialmente vacío)
        panelFechas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(panelFechas);

        btnGenerar = new JButton("Generar Reporte");
        topPanel.add(btnGenerar);

        return topPanel;
    }

    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout());

        // Área de resultados
        txtResultado = new JTextArea();
        txtResultado.setEditable(false);
        txtResultado.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(txtResultado);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Resultados del Reporte"));

        centerPanel.add(scrollPane, BorderLayout.CENTER);

        return centerPanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        btnExportar = new JButton("Exportar a CSV");
        btnVolver = new JButton("Volver al Dashboard");

        bottomPanel.add(btnExportar);
        bottomPanel.add(btnVolver);

        return bottomPanel;
    }

    // ===== MÉTODOS PÚBLICOS PARA ACTUALIZAR LA VISTA =====

    /**
     * Actualiza el área de resultados con el reporte generado
     */
    public void mostrarResultado(String resultado) {
        txtResultado.setText(resultado);
    }

    /**
     * Actualiza el panel de fechas según el tipo de reporte seleccionado
     */
    public void actualizarPanelFechas(String tipoReporte) {
        panelFechas.removeAll();

        switch (tipoReporte) {
            case "Ventas por Período":
            case "Ingresos por Fecha":
                panelFechas.add(new JLabel("Desde:"));
                JTextField txtDesde = new JTextField("01/01/2024", 10);
                panelFechas.add(txtDesde);

                panelFechas.add(new JLabel("Hasta:"));
                JTextField txtHasta = new JTextField("31/12/2024", 10);
                panelFechas.add(txtHasta);
                break;

            case "Películas Más Populares":
            case "Ocupación de Salas":
                panelFechas.add(new JLabel("Mes:"));
                JComboBox<String> cmbMes = new JComboBox<>(new String[]{
                        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
                        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
                });
                panelFechas.add(cmbMes);

                panelFechas.add(new JLabel("Año:"));
                JTextField txtAnio = new JTextField("2024", 5);
                panelFechas.add(txtAnio);
                break;

            case "Clientes Más Activos":
                // No necesita fechas
                break;
        }

        panelFechas.revalidate();
        panelFechas.repaint();
    }

    // ===== GETTERS PARA EL CONTROLADOR =====

    public JComboBox<String> getCmbTipoReporte() { return cmbTipoReporte; }
    public JButton getBtnGenerar() { return btnGenerar; }
    public JButton getBtnExportar() { return btnExportar; }
    public JButton getBtnVolver() { return btnVolver; }
    public JPanel getPanelFechas() { return panelFechas; }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    // Agrega este método a tu clase ReportesView
    public JTextArea getTxtResultado() {
        return txtResultado;
    }
}