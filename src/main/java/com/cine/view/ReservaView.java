package com.cine.view;

import com.cine.model.Funcion;
import com.cine.model.Reserva;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Vista para realizar reservas de entradas.
 */
public class ReservaView extends JFrame {
    private JTable tablaFunciones;
    private DefaultTableModel modeloTabla;
    private JButton btnReservar;
    private JButton btnVerDetalles;
    private JButton btnVolver;
    private JComboBox<String> cmbFiltroFecha;
    private JComboBox<String> cmbFiltroGenero;
    private JTextField txtCantidadEntradas;
    private JLabel lblPrecioTotal;

    public ReservaView() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Reserva de Entradas - Cine System");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(createTopPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // Filtros
        topPanel.add(new JLabel("Filtrar por fecha:"));
        cmbFiltroFecha = new JComboBox<>(new String[]{"Todas", "Hoy", "Mañana", "Esta semana"});
        topPanel.add(cmbFiltroFecha);

        topPanel.add(Box.createHorizontalStrut(20));

        topPanel.add(new JLabel("Filtrar por género:"));
        cmbFiltroGenero = new JComboBox<>(new String[]{"Todos", "Acción", "Ciencia Ficción", "Animación"});
        topPanel.add(cmbFiltroGenero);

        return topPanel;
    }

    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout());

        // Tabla de funciones disponibles
        String[] columnNames = {"ID", "Película", "Sala", "Fecha", "Hora", "Precio", "Asientos Disp."};
        modeloTabla = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaFunciones = new JTable(modeloTabla);
        tablaFunciones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tablaFunciones);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        return centerPanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout());

        // Panel de información de reserva
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.add(new JLabel("Cantidad de entradas:"));
        txtCantidadEntradas = new JTextField("1", 3);
        txtCantidadEntradas.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { actualizarPrecio(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { actualizarPrecio(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { actualizarPrecio(); }
        });
        infoPanel.add(txtCantidadEntradas);

        infoPanel.add(new JLabel("Precio total:"));
        lblPrecioTotal = new JLabel("$0.00");
        infoPanel.add(lblPrecioTotal);

        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnVerDetalles = new JButton("Ver Detalles Película");
        btnReservar = new JButton("Reservar Entradas");
        btnVolver = new JButton("Volver");

        buttonPanel.add(btnVerDetalles);
        buttonPanel.add(btnReservar);
        buttonPanel.add(btnVolver);

        bottomPanel.add(infoPanel, BorderLayout.WEST);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);

        return bottomPanel;
    }

    /**
     * Actualiza la tabla con las funciones disponibles
     */
    public void actualizarTablaFunciones(List<Funcion> funciones) {
        modeloTabla.setRowCount(0);
        for (Funcion funcion : funciones) {
            Object[] rowData = {
                    funcion.getId(),
                    funcion.getPelicula().getTitulo(),
                    funcion.getSala().getNombre(),
                    funcion.getFechaFormateada(),
                    funcion.getHoraFormateada(),
                    funcion.getPrecioFormateado(),
                    funcion.getAsientosDisponibles() + "/" + funcion.getSala().getCapacidad()
            };
            modeloTabla.addRow(rowData);
        }
    }

    /**
     * Actualiza el precio total basado en la función seleccionada y cantidad
     */
    public void actualizarPrecio() {  // CAMBIADO DE private A public
        try {
            int selectedRow = tablaFunciones.getSelectedRow();
            if (selectedRow != -1) {
                double precioUnitario = getPrecioDesdeFila(selectedRow);
                int cantidad = Integer.parseInt(txtCantidadEntradas.getText());
                double total = precioUnitario * cantidad;
                lblPrecioTotal.setText(String.format("$%.2f", total));
            }
        } catch (NumberFormatException e) {
            lblPrecioTotal.setText("$0.00");
        }
    }

    /**
     * Obtiene el precio de la función desde la fila seleccionada
     */
    private double getPrecioDesdeFila(int row) {
        String precioStr = (String) tablaFunciones.getValueAt(row, 5);
        return Double.parseDouble(precioStr.replace("$", "").trim());
    }

    /**
     * Muestra el diálogo de confirmación de reserva
     */
    public boolean mostrarConfirmacionReserva(Funcion funcion, int cantidad, double total) {
        String mensaje = String.format(
                "<html><div style='width:300px;'>" +
                        "<h3>Confirmar Reserva</h3>" +
                        "<b>Película:</b> %s<br>" +
                        "<b>Sala:</b> %s<br>" +
                        "<b>Fecha y Hora:</b> %s %s<br>" +
                        "<b>Entradas:</b> %d<br>" +
                        "<b>Total:</b> $%.2f<br><br>" +
                        "¿Confirmar reserva?" +
                        "</div></html>",
                funcion.getPelicula().getTitulo(),
                funcion.getSala().getNombre(),
                funcion.getFechaFormateada(),
                funcion.getHoraFormateada(),
                cantidad,
                total
        );

        int result = JOptionPane.showConfirmDialog(
                this,
                mensaje,
                "Confirmar Reserva",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        return result == JOptionPane.YES_OPTION;
    }

    /**
     * Muestra los detalles completos de la película
     */
    public void mostrarDetallesPelicula(Funcion funcion) {
        JDialog dialog = new JDialog(this, "Detalles de Película", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Información de la película
        JTextArea txtDetalles = new JTextArea();
        txtDetalles.setText(
                "Título: " + funcion.getPelicula().getTitulo() + "\n\n" +
                        "Género: " + funcion.getPelicula().getGenero() + "\n" +
                        "Duración: " + funcion.getPelicula().getDuracionFormateada() + "\n" +
                        "Clasificación: " + funcion.getPelicula().getClasificacion() + "\n\n" +
                        "Sinopsis:\n" + funcion.getPelicula().getSinopsis()
        );
        txtDetalles.setEditable(false);
        txtDetalles.setBackground(panel.getBackground());
        JScrollPane scrollDetalles = new JScrollPane(txtDetalles);

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dialog.dispose());

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.add(btnCerrar);

        panel.add(scrollDetalles, BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    /**
     * Muestra el comprobante de reserva
     */
    public void mostrarComprobanteReserva(Reserva reserva) {
        String mensaje = String.format(
                "<html><div style='width:350px; text-align:center;'>" +
                        "<h2>🎟️ Reserva Confirmada</h2>" +
                        "<div style='border:2px solid #4CAF50; padding:15px; border-radius:10px; background:#f9f9f9;'>" +
                        "<h3>%s</h3>" +
                        "<b>Código de Reserva:</b><br><span style='font-size:18px; color:#2196F3;'>%s</span><br><br>" +
                        "<b>Sala:</b> %s<br>" +
                        "<b>Fecha:</b> %s<br>" +
                        "<b>Hora:</b> %s<br>" +
                        "<b>Entradas:</b> %d<br>" +
                        "<b>Total Pagado:</b> $%.2f<br><br>" +
                        "<small>Presente este código en taquilla</small>" +
                        "</div></div></html>",
                reserva.getFuncion().getPelicula().getTitulo(),
                reserva.getCodigoReserva(),
                reserva.getFuncion().getSala().getNombre(),
                reserva.getFuncion().getFechaFormateada(),
                reserva.getFuncion().getHoraFormateada(),
                reserva.getCantidadEntradas(),
                reserva.getTotal()
        );

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Reserva Exitosa",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // Getters
    public JButton getBtnReservar() { return btnReservar; }
    public JButton getBtnVerDetalles() { return btnVerDetalles; }
    public JButton getBtnVolver() { return btnVolver; }
    public JTable getTablaFunciones() { return tablaFunciones; }
    public JTextField getTxtCantidadEntradas() { return txtCantidadEntradas; }
    public JComboBox<String> getCmbFiltroFecha() { return cmbFiltroFecha; }
    public JComboBox<String> getCmbFiltroGenero() { return cmbFiltroGenero; }

    public int getCantidadEntradas() {
        try {
            return Integer.parseInt(txtCantidadEntradas.getText());
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    public int getFuncionSeleccionadaId() {
        int selectedRow = tablaFunciones.getSelectedRow();
        if (selectedRow != -1) {
            return (int) tablaFunciones.getValueAt(selectedRow, 0);
        }
        return -1;
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }
}