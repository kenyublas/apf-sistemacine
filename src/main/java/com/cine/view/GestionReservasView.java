package com.cine.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Vista para que los empleados gestionen todas las reservas del sistema
 */
public class GestionReservasView extends JFrame {
    private JTable tablaReservas;
    private DefaultTableModel modeloTabla;
    private JButton btnCancelarReserva;
    private JButton btnActualizar;
    private JButton btnVolver;
    private JComboBox<String> cmbFiltroEstado;

    public GestionReservasView() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Gestión de Reservas - Empleado");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 500);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(createTopPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        topPanel.add(new JLabel("Filtrar por estado:"));
        cmbFiltroEstado = new JComboBox<>(new String[]{"Todas", "CONFIRMADA", "PENDIENTE", "CANCELADA"});
        topPanel.add(cmbFiltroEstado);

        btnActualizar = new JButton("Actualizar Lista");
        topPanel.add(btnActualizar);

        return topPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());

        String[] columnNames = {"Código", "Cliente", "Película", "Sala", "Fecha", "Hora", "Entradas", "Total", "Estado"};
        modeloTabla = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaReservas = new JTable(modeloTabla);
        tablaReservas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tablaReservas);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        btnCancelarReserva = new JButton("Cancelar Reserva Seleccionada");
        btnVolver = new JButton("Volver al Dashboard");

        bottomPanel.add(btnCancelarReserva);
        bottomPanel.add(btnVolver);

        return bottomPanel;
    }

    public void actualizarTablaReservas(java.util.List<Object[]> reservas) {
        modeloTabla.setRowCount(0);
        for (Object[] reserva : reservas) {
            modeloTabla.addRow(reserva);
        }
    }

    public String getReservaSeleccionadaCodigo() {
        int selectedRow = tablaReservas.getSelectedRow();
        if (selectedRow != -1) {
            return (String) tablaReservas.getValueAt(selectedRow, 0);
        }
        return null;
    }

    public boolean confirmarCancelacion() {
        int result = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea cancelar esta reserva?",
                "Confirmar Cancelación",
                JOptionPane.YES_NO_OPTION
        );
        return result == JOptionPane.YES_OPTION;
    }

    // Getters
    public JButton getBtnCancelarReserva() { return btnCancelarReserva; }
    public JButton getBtnActualizar() { return btnActualizar; }
    public JButton getBtnVolver() { return btnVolver; }
    public JComboBox<String> getCmbFiltroEstado() { return cmbFiltroEstado; }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }
}
