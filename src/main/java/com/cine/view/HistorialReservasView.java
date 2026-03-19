package com.cine.view;

import com.cine.model.Reserva;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Vista para ver el historial de reservas de un cliente.
 */
public class HistorialReservasView extends JFrame {
    private JTable tablaReservas;
    private DefaultTableModel modeloTabla;
    private JButton btnCancelar;
    private JButton btnVerComprobante;
    private JButton btnActualizar;
    private JButton btnVolver;
    private JComboBox<String> cmbFiltroEstado;

    public HistorialReservasView() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Mi Historial de Reservas");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 500);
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

        btnActualizar = new JButton("Actualizar");
        topPanel.add(btnActualizar);

        return topPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());

        String[] columnNames = {"Código", "Película", "Fecha Función", "Hora", "Entradas", "Total", "Estado", "Fecha Reserva"};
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

        btnVerComprobante = new JButton("Ver Comprobante");
        btnCancelar = new JButton("Cancelar Reserva");
        btnVolver = new JButton("Volver");

        bottomPanel.add(btnVerComprobante);
        bottomPanel.add(btnCancelar);
        bottomPanel.add(btnVolver);

        return bottomPanel;
    }

    /**
     * Actualiza la tabla con las reservas del cliente
     */
    public void actualizarTablaReservas(List<Reserva> reservas) {
        modeloTabla.setRowCount(0);
        for (Reserva reserva : reservas) {
            Object[] rowData = {
                    reserva.getCodigoReserva(),
                    reserva.getFuncion().getPelicula().getTitulo(),
                    reserva.getFuncion().getFechaFormateada(),
                    reserva.getFuncion().getHoraFormateada(),
                    reserva.getCantidadEntradas(),
                    reserva.getTotalFormateado(),
                    reserva.getEstado(),
                    reserva.getFechaReservaFormateada()
            };
            modeloTabla.addRow(rowData);
        }
    }

    /**
     * Obtiene la reserva seleccionada
     */
    public String getReservaSeleccionadaCodigo() {
        int selectedRow = tablaReservas.getSelectedRow();
        if (selectedRow != -1) {
            return (String) tablaReservas.getValueAt(selectedRow, 0);
        }
        return null;
    }

    /**
     * Muestra el comprobante de una reserva
     */
    public void mostrarComprobanteReserva(Reserva reserva) {
        String mensaje = String.format(
                "<html><div style='width:350px; text-align:center;'>" +
                        "<h2>🎟️ Comprobante de Reserva</h2>" +
                        "<div style='border:2px solid #2196F3; padding:15px; border-radius:10px; background:#f9f9f9;'>" +
                        "<h3>%s</h3>" +
                        "<b>Código:</b> <span style='font-size:16px; color:#2196F3;'>%s</span><br>" +
                        "<b>Estado:</b> %s<br>" +
                        "<b>Sala:</b> %s<br>" +
                        "<b>Fecha:</b> %s<br>" +
                        "<b>Hora:</b> %s<br>" +
                        "<b>Entradas:</b> %d<br>" +
                        "<b>Total:</b> $%.2f<br>" +
                        "<b>Fecha Reserva:</b> %s<br>" +
                        "</div></div></html>",
                reserva.getFuncion().getPelicula().getTitulo(),
                reserva.getCodigoReserva(),
                reserva.getEstado(),
                reserva.getFuncion().getSala().getNombre(),
                reserva.getFuncion().getFechaFormateada(),
                reserva.getFuncion().getHoraFormateada(),
                reserva.getCantidadEntradas(),
                reserva.getTotal(),
                reserva.getFechaReservaFormateada()
        );

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Comprobante de Reserva",
                JOptionPane.INFORMATION_MESSAGE
        );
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
    public JButton getBtnCancelar() { return btnCancelar; }
    public JButton getBtnVerComprobante() { return btnVerComprobante; }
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