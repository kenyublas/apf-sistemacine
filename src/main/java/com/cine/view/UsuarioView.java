package com.cine.view;

import com.cine.model.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Vista para la gestión de usuarios (solo para administradores)
 */
public class UsuarioView extends JFrame {
    private JTable tablaUsuarios;
    private DefaultTableModel modeloTabla;
    private JButton btnAgregar;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnCambiarPassword;
    private JButton btnActualizar;
    private JButton btnVolver;
    private JComboBox<String> cmbFiltroTipo;
    private JComboBox<String> cmbFiltroEstado;

    public UsuarioView() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Gestión de Usuarios - Administrador");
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

        btnAgregar = new JButton("Agregar Usuario");
        btnActualizar = new JButton("Actualizar Lista");
        topPanel.add(btnAgregar);
        topPanel.add(btnActualizar);

        topPanel.add(Box.createHorizontalStrut(20));

        // Filtros
        topPanel.add(new JLabel("Filtrar por tipo:"));
        cmbFiltroTipo = new JComboBox<>(new String[]{"Todos", "ADMIN", "EMPLEADO", "CLIENTE"});
        topPanel.add(cmbFiltroTipo);

        topPanel.add(new JLabel("Filtrar por estado:"));
        cmbFiltroEstado = new JComboBox<>(new String[]{"Todos", "Activos", "Inactivos"});
        topPanel.add(cmbFiltroEstado);

        return topPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());

        String[] columnNames = {"ID", "Username", "Tipo", "Estado", "Contraseña"};
        modeloTabla = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaUsuarios = new JTable(modeloTabla);
        tablaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tablaUsuarios);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        btnEditar = new JButton("Editar Usuario");
        btnCambiarPassword = new JButton("Cambiar Contraseña");
        btnEliminar = new JButton("Activar/Desactivar");
        btnVolver = new JButton("Volver al Dashboard");

        bottomPanel.add(btnEditar);
        bottomPanel.add(btnCambiarPassword);
        bottomPanel.add(btnEliminar);
        bottomPanel.add(btnVolver);

        return bottomPanel;
    }

    public void actualizarTablaUsuarios(List<Usuario> usuarios) {
        modeloTabla.setRowCount(0);
        for (Usuario usuario : usuarios) {
            Object[] rowData = {
                    usuario.getId(),
                    usuario.getUsername(),
                    usuario.getTipoUsuario(),
                    usuario.isActivo() ? "🟢 Activo" : "🔴 Inactivo",
                    "••••••••"
            };
            modeloTabla.addRow(rowData);
        }
    }

    public Usuario mostrarFormularioUsuario(Usuario usuario) {
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));

        JTextField txtUsername = new JTextField(20);
        JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"ADMIN", "EMPLEADO", "CLIENTE"});
        JCheckBox chkActivo = new JCheckBox("Usuario activo");

        if (usuario != null) {
            txtUsername.setText(usuario.getUsername());
            cmbTipo.setSelectedItem(usuario.getTipoUsuario());
            chkActivo.setSelected(usuario.isActivo());
        } else {
            // Valores por defecto para nuevo usuario
            chkActivo.setSelected(true);
        }

        panel.add(new JLabel("Username:"));
        panel.add(txtUsername);
        panel.add(new JLabel("Tipo de Usuario:"));
        panel.add(cmbTipo);
        panel.add(new JLabel("Estado:"));
        panel.add(chkActivo);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                usuario == null ? "Agregar Usuario" : "Editar Usuario",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            if (txtUsername.getText().trim().isEmpty()) {
                mostrarError("El campo Username es obligatorio.");
                return null;
            }

            Usuario nuevoUsuario = new Usuario();
            nuevoUsuario.setUsername(txtUsername.getText().trim());
            nuevoUsuario.setTipoUsuario((String) cmbTipo.getSelectedItem());
            nuevoUsuario.setActivo(chkActivo.isSelected());

            if (usuario != null) {
                nuevoUsuario.setId(usuario.getId());
                // Mantener la contraseña existente
                nuevoUsuario.setPassword(usuario.getPassword());
            } else {
                // Para nuevo usuario, establecer contraseña por defecto
                nuevoUsuario.setPassword("123456"); // Contraseña por defecto
            }

            return nuevoUsuario;
        }

        return null;
    }

    public String mostrarFormularioPassword() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));

        JPasswordField txtPassword = new JPasswordField(20);
        JPasswordField txtConfirmar = new JPasswordField(20);

        panel.add(new JLabel("Nueva Contraseña:"));
        panel.add(txtPassword);
        panel.add(new JLabel("Confirmar Contraseña:"));
        panel.add(txtConfirmar);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Cambiar Contraseña",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String password = new String(txtPassword.getPassword());
            String confirmar = new String(txtConfirmar.getPassword());

            if (password.isEmpty()) {
                mostrarError("La contraseña no puede estar vacía.");
                return null;
            }

            if (password.length() < 4) {
                mostrarError("La contraseña debe tener al menos 4 caracteres.");
                return null;
            }

            if (!password.equals(confirmar)) {
                mostrarError("Las contraseñas no coinciden.");
                return null;
            }

            return password;
        }

        return null;
    }

    public int getUsuarioSeleccionadoId() {
        int selectedRow = tablaUsuarios.getSelectedRow();
        if (selectedRow != -1) {
            return (int) tablaUsuarios.getValueAt(selectedRow, 0);
        }
        return -1;
    }

    public String getUsuarioSeleccionadoUsername() {
        int selectedRow = tablaUsuarios.getSelectedRow();
        if (selectedRow != -1) {
            return (String) tablaUsuarios.getValueAt(selectedRow, 1);
        }
        return null;
    }

    public boolean getUsuarioSeleccionadoActivo() {
        int selectedRow = tablaUsuarios.getSelectedRow();
        if (selectedRow != -1) {
            String estado = (String) tablaUsuarios.getValueAt(selectedRow, 3);
            return estado.contains("Activo");
        }
        return false;
    }

    public boolean confirmarAccion(String mensaje) {
        int result = JOptionPane.showConfirmDialog(
                this,
                mensaje,
                "Confirmar Acción",
                JOptionPane.YES_NO_OPTION
        );
        return result == JOptionPane.YES_OPTION;
    }

    // Getters
    public JButton getBtnAgregar() { return btnAgregar; }
    public JButton getBtnEditar() { return btnEditar; }
    public JButton getBtnEliminar() { return btnEliminar; }
    public JButton getBtnCambiarPassword() { return btnCambiarPassword; }
    public JButton getBtnActualizar() { return btnActualizar; }
    public JButton getBtnVolver() { return btnVolver; }
    public JComboBox<String> getCmbFiltroTipo() { return cmbFiltroTipo; }
    public JComboBox<String> getCmbFiltroEstado() { return cmbFiltroEstado; }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }
}