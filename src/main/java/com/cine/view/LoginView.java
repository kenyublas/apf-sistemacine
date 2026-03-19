package com.cine.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class LoginView extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnCancel;
    private JButton btnRegistrar;

    public LoginView() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Sistema de Cine - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 200);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel principal
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Título
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel lblTitulo = new JLabel("Iniciar Sesión", JLabel.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(lblTitulo, gbc);

        // Usuario
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Usuario:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        txtUsername = new JTextField(15);
        panel.add(txtUsername, gbc);

        // Contraseña
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Contraseña:"), gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        txtPassword = new JPasswordField(15);
        panel.add(txtPassword, gbc);

        // Botones
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout());

        btnLogin = new JButton("Iniciar Sesión");
        btnCancel = new JButton("Cancelar");
        btnRegistrar = new JButton("Registrarse");

        buttonPanel.add(btnLogin);
        buttonPanel.add(btnCancel);
        buttonPanel.add(btnRegistrar);

        panel.add(buttonPanel, gbc);

        add(panel);
    }

    // Getters
    public String getUsername() { return txtUsername.getText(); }
    public String getPassword() { return new String(txtPassword.getPassword()); }

    // Setters para listeners
    public void setLoginListener(ActionListener listener) {
        btnLogin.addActionListener(listener);
    }

    public void setCancelListener(ActionListener listener) {
        btnCancel.addActionListener(listener);
    }

    public void setRegistrarListener(ActionListener listener) {
        btnRegistrar.addActionListener(listener);
    }

    // Métodos de utilidad
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error de Login", JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarExito(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    public void limpiarCampos() {
        txtUsername.setText("");
        txtPassword.setText("");
        txtUsername.requestFocus();
    }

    public void cerrar() {
        this.dispose();
    }

    /**
     * Muestra un diálogo para registrar un nuevo cliente
     */
    public String[] mostrarFormularioRegistro() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));

        JTextField txtNuevoUsername = new JTextField(15);
        JPasswordField txtNuevaPassword = new JPasswordField(15);
        JTextField txtNombreCompleto = new JTextField(15);
        JTextField txtEmail = new JTextField(15);
        JTextField txtTelefono = new JTextField(15);

        panel.add(new JLabel("Usuario:"));
        panel.add(txtNuevoUsername);
        panel.add(new JLabel("Contraseña:"));
        panel.add(txtNuevaPassword);
        panel.add(new JLabel("Nombre Completo:"));
        panel.add(txtNombreCompleto);
        panel.add(new JLabel("Email:"));
        panel.add(txtEmail);
        panel.add(new JLabel("Teléfono:"));
        panel.add(txtTelefono);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Registro de Nuevo Cliente",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String[] datos = {
                    txtNuevoUsername.getText().trim(),
                    new String(txtNuevaPassword.getPassword()),
                    txtNombreCompleto.getText().trim(),
                    txtEmail.getText().trim(),
                    txtTelefono.getText().trim()
            };

            // Validar que todos los campos estén completos
            for (String dato : datos) {
                if (dato.isEmpty()) {
                    mostrarError("Todos los campos son obligatorios.");
                    return null;
                }
            }

            return datos;
        }

        return null;
    }
}