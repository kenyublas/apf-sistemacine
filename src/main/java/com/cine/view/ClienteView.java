package com.cine.view;

import com.cine.model.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Vista para la gestión de clientes (solo para administradores)
 */
public class ClienteView extends JFrame {
    private JTable tablaClientes;
    private DefaultTableModel modeloTabla;
    private JButton btnEditar;
    private JButton btnVerReservas;
    private JButton btnVerEstadisticas;
    private JButton btnActualizar;
    private JButton btnVolver;
    private JTextField txtBuscar;
    private JComboBox<String> cmbFiltroFecha;

    public ClienteView() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Gestión de Clientes - Administrador");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 500);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(createTopPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        btnActualizar = new JButton("Actualizar Lista");
        btnVerEstadisticas = new JButton("Ver Estadísticas");
        topPanel.add(btnActualizar);
        topPanel.add(btnVerEstadisticas);

        topPanel.add(Box.createHorizontalStrut(20));

        // Búsqueda
        topPanel.add(new JLabel("Buscar por nombre:"));
        txtBuscar = new JTextField(15);
        topPanel.add(txtBuscar);

        JButton btnBuscar = new JButton("Buscar");
        topPanel.add(btnBuscar);

        topPanel.add(Box.createHorizontalStrut(20));

        // Filtro por fecha
        topPanel.add(new JLabel("Filtrar por fecha:"));
        cmbFiltroFecha = new JComboBox<>(new String[]{"Todas", "Hoy", "Esta semana", "Este mes"});
        topPanel.add(cmbFiltroFecha);

        return topPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());

        String[] columnNames = {"ID", "Nombre Completo", "Email", "Teléfono", "Fecha Registro", "Usuario"};
        modeloTabla = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaClientes = new JTable(modeloTabla);
        tablaClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tablaClientes);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        btnEditar = new JButton("Editar Cliente");
        btnVerReservas = new JButton("Ver Historial de Reservas");
        btnVolver = new JButton("Volver al Dashboard");

        bottomPanel.add(btnEditar);
        bottomPanel.add(btnVerReservas);
        bottomPanel.add(btnVolver);

        return bottomPanel;
    }

    public void actualizarTablaClientes(List<Cliente> clientes) {
        modeloTabla.setRowCount(0);
        for (Cliente cliente : clientes) {
            Object[] rowData = {
                    cliente.getId(),
                    cliente.getNombreCompleto(),
                    cliente.getEmail() != null ? cliente.getEmail() : "No especificado",
                    cliente.getTelefono() != null ? cliente.getTelefono() : "No especificado",
                    cliente.getFechaRegistro().toString(),
                    cliente.getUsuario() != null ? cliente.getUsuario().getUsername() : "N/A"
            };
            modeloTabla.addRow(rowData);
        }
    }

    public Cliente mostrarFormularioEdicion(Cliente cliente) {
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));

        JTextField txtNombre = new JTextField(20);
        JTextField txtEmail = new JTextField(20);
        JTextField txtTelefono = new JTextField(20);
        JLabel lblUsuario = new JLabel();

        if (cliente != null) {
            txtNombre.setText(cliente.getNombreCompleto());
            txtEmail.setText(cliente.getEmail() != null ? cliente.getEmail() : "");
            txtTelefono.setText(cliente.getTelefono() != null ? cliente.getTelefono() : "");
            lblUsuario.setText(cliente.getUsuario() != null ? cliente.getUsuario().getUsername() : "N/A");
        }

        panel.add(new JLabel("Nombre Completo:"));
        panel.add(txtNombre);
        panel.add(new JLabel("Email:"));
        panel.add(txtEmail);
        panel.add(new JLabel("Teléfono:"));
        panel.add(txtTelefono);
        panel.add(new JLabel("Usuario:"));
        panel.add(lblUsuario);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Editar Información del Cliente",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            if (txtNombre.getText().trim().isEmpty()) {
                mostrarError("El campo Nombre Completo es obligatorio.");
                return null;
            }

            Cliente clienteEditado = new Cliente();
            clienteEditado.setId(cliente.getId());
            clienteEditado.setUsuario(cliente.getUsuario());
            clienteEditado.setNombreCompleto(txtNombre.getText().trim());
            clienteEditado.setEmail(txtEmail.getText().trim().isEmpty() ? null : txtEmail.getText().trim());
            clienteEditado.setTelefono(txtTelefono.getText().trim().isEmpty() ? null : txtTelefono.getText().trim());
            clienteEditado.setFechaRegistro(cliente.getFechaRegistro());

            return clienteEditado;
        }

        return null;
    }

    public void mostrarEstadisticas(Map<String, Object> estadisticas) {
        StringBuilder mensaje = new StringBuilder();
        mensaje.append("<html><div style='width:300px;'>");
        mensaje.append("<h3>📊 Estadísticas de Clientes</h3>");
        mensaje.append("<b>Total de Clientes:</b> ").append(estadisticas.get("totalClientes")).append("<br>");
        mensaje.append("<b>Clientes con Email:</b> ").append(estadisticas.get("clientesConEmail")).append("<br>");
        mensaje.append("<b>Clientes con Teléfono:</b> ").append(estadisticas.get("clientesConTelefono")).append("<br>");

        if (estadisticas.containsKey("clienteMasReciente")) {
            mensaje.append("<b>Cliente más reciente:</b> ").append(estadisticas.get("clienteMasReciente")).append("<br>");
        }

        mensaje.append("</div></html>");

        JOptionPane.showMessageDialog(
                this,
                mensaje.toString(),
                "Estadísticas de Clientes",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    public void mostrarHistorialReservas(Cliente cliente, List<Object[]> reservas) {
        JDialog dialog = new JDialog(this, "Historial de Reservas - " + cliente.getNombreCompleto(), true);
        dialog.setSize(800, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Información del cliente
        JLabel lblInfo = new JLabel(
                "<html><b>Cliente:</b> " + cliente.getNombreCompleto() +
                        " | <b>Total de reservas:</b> " + reservas.size() + "</html>"
        );
        panel.add(lblInfo, BorderLayout.NORTH);

        // Tabla de reservas
        String[] columnNames = {"Código", "Película", "Sala", "Fecha", "Entradas", "Total", "Estado"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);

        for (Object[] reserva : reservas) {
            model.addRow(reserva);
        }

        JTable tabla = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(tabla);
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dialog.dispose());

        JPanel panelBotones = new JPanel();
        panelBotones.add(btnCerrar);
        panel.add(panelBotones, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    public int getClienteSeleccionadoId() {
        int selectedRow = tablaClientes.getSelectedRow();
        if (selectedRow != -1) {
            return (int) tablaClientes.getValueAt(selectedRow, 0);
        }
        return -1;
    }

    public String getTextoBusqueda() {
        return txtBuscar.getText().trim();
    }

    public String getFiltroFecha() {
        return (String) cmbFiltroFecha.getSelectedItem();
    }

    // Getters para los botones
    public JButton getBtnEditar() { return btnEditar; }
    public JButton getBtnVerReservas() { return btnVerReservas; }
    public JButton getBtnVerEstadisticas() { return btnVerEstadisticas; }
    public JButton getBtnActualizar() { return btnActualizar; }
    public JButton getBtnVolver() { return btnVolver; }
    public JTextField getTxtBuscar() { return txtBuscar; }
    public JComboBox<String> getCmbFiltroFecha() { return cmbFiltroFecha; }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }
}