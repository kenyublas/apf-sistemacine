package com.cine.controller;

import com.cine.model.Cliente;
import com.cine.model.Usuario;
import com.cine.service.AuthService;
import com.cine.service.ClienteService;
import com.cine.view.ClienteDashboardView;
import com.cine.view.EmpleadoDashboardView;
import com.cine.view.LoginView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Añadir estos imports
import com.cine.view.AdminDashboardView;

public class LoginController {
    private LoginView view;
    private AuthService authService;

    public LoginController(LoginView view, AuthService authService) {
        this.view = view;
        this.authService = authService;

        // Configurar listeners
        this.view.setLoginListener(new LoginListener());
        this.view.setCancelListener(new CancelListener());
        this.view.setRegistrarListener(new RegistrarListener());

        // Hacer visible la vista
        this.view.setVisible(true);
    }

    private class LoginListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String username = view.getUsername();
            String password = view.getPassword();

            // Validaciones básicas
            if (username.isEmpty() || password.isEmpty()) {
                view.mostrarError("Por favor, complete todos los campos");
                return;
            }

            if (username.length() < 3) {
                view.mostrarError("El usuario debe tener al menos 3 caracteres");
                return;
            }

            // Intentar autenticar
            Usuario usuario = authService.autenticar(username, password);

            if (usuario != null) {
                view.mostrarExito("¡Bienvenido " + usuario.getUsername() + "!");
                view.cerrar();
                redirigirSegunRol(usuario);
            } else {
                view.mostrarError("Usuario o contraseña incorrectos");
                view.limpiarCampos();
            }
        }
    }

    private class CancelListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            System.exit(0);
        }
    }

    private class RegistrarListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            registrarNuevoCliente();
        }
    }

    private void registrarNuevoCliente() {
        String[] datosRegistro = view.mostrarFormularioRegistro();

        if (datosRegistro != null) {
            String username = datosRegistro[0];
            String password = datosRegistro[1];
            String nombreCompleto = datosRegistro[2];
            String email = datosRegistro[3];
            String telefono = datosRegistro[4];

            boolean exito = authService.registrarCliente(username, password, nombreCompleto, email, telefono);

            if (exito) {
                view.mostrarExito("¡Registro exitoso! Ahora puede iniciar sesión.");
                view.limpiarCampos();
            } else {
                view.mostrarError("Error en el registro. El usuario ya existe o hay datos inválidos.");
            }
        }
    }

    private void redirigirSegunRol(Usuario usuario) {
        String tipoUsuario = usuario.getTipoUsuario();
        System.out.println("🔐 Usuario autenticado: " + usuario.getUsername() +
                " | Tipo: " + tipoUsuario);

        // Cerrar la vista de login
        view.cerrar();

        // Abrir el dashboard correspondiente en el EDT de Swing
        SwingUtilities.invokeLater(() -> {
            switch (tipoUsuario) {
                case "ADMIN":
                    abrirDashboardAdmin(usuario);
                    break;
                case "EMPLEADO":
                    abrirDashboardEmpleado(usuario);
                    break;
                case "CLIENTE":
                    abrirDashboardCliente(usuario);
                    break;
                default:
                    JOptionPane.showMessageDialog(null,
                            "Tipo de usuario no reconocido: " + tipoUsuario,
                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    /**
     * Abre el dashboard para usuarios Cliente
     */
    private void abrirDashboardCliente(Usuario usuario) {
        // Obtener el cliente asociado al usuario
        ClienteService clienteService = new ClienteService();
        Cliente cliente = clienteService.obtenerClientePorUsuarioId(usuario.getId());

        if (cliente == null) {
            // Si no existe el cliente, crear uno automáticamente
            cliente = clienteService.crearClienteDesdeUsuario(
                    usuario,
                    usuario.getUsername(), // Usar username como nombre inicial
                    null,
                    null
            );

            if (cliente == null) {
                JOptionPane.showMessageDialog(null,
                        "Error al crear perfil de cliente.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // Mostrar el dashboard de cliente
        ClienteDashboardView clienteView = new ClienteDashboardView(usuario, cliente);
        new ClienteDashboardController(clienteView, cliente);
    }

    private void abrirDashboardAdmin(Usuario usuario) {
        AdminDashboardView adminView = new AdminDashboardView(usuario);
        new AdminDashboardController(adminView);
    }

    private void abrirDashboardEmpleado(Usuario usuario) {
        EmpleadoDashboardView empleadoView = new EmpleadoDashboardView(usuario);
        new EmpleadoDashboardController(empleadoView);
    }


}
