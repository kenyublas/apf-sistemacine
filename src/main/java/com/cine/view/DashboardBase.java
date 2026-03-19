package com.cine.view;

import com.cine.model.Usuario;

import javax.swing.*;
import java.awt.*;

/**
 * Clase base abstracta para todos los dashboards del sistema.
 * Proporciona funcionalidades comunes como el header con información del usuario
 * y métodos para navegación.
 */
public abstract class DashboardBase extends JFrame {
    protected Usuario usuarioLogueado;

    public DashboardBase(Usuario usuario, String titulo) {
        this.usuarioLogueado = usuario;
        initializeBaseUI(titulo);
    }

    /**
     * Inicializa la interfaz de usuario base común a todos los dashboards
     * @param titulo El título específico de cada dashboard
     */
    private void initializeBaseUI(String titulo) {
        setTitle("Sistema de Cine - " + titulo);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null); // Centrar en pantalla

        // Crear layout principal
        setLayout(new BorderLayout());

        // Agregar header con información del usuario
        add(createHeaderPanel(), BorderLayout.NORTH);
    }

    /**
     * Crea el panel del header que muestra información del usuario logueado
     * @return JPanel con la información del usuario
     */
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(70, 130, 180)); // Color azul
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // Información del usuario
        JLabel userInfo = new JLabel(
                String.format("Usuario: %s | Rol: %s",
                        usuarioLogueado.getUsername(),
                        usuarioLogueado.getTipoUsuario())
        );
        userInfo.setForeground(Color.WHITE);
        userInfo.setFont(new Font("Arial", Font.BOLD, 14));

        // Botón de logout
        JButton btnLogout = new JButton("Cerrar Sesión");
        btnLogout.addActionListener(e -> logout());

        headerPanel.add(userInfo, BorderLayout.WEST);
        headerPanel.add(btnLogout, BorderLayout.EAST);

        return headerPanel;
    }

    /**
     * Cierra la sesión actual y vuelve al login
     */
    protected void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea cerrar sesión?",
                "Confirmar cierre de sesión",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose(); // Cierra el dashboard actual
            // Volver a mostrar el login
            new com.cine.controller.LoginController(
                    new LoginView(),
                    new com.cine.service.AuthService()
            );
        }
    }

    /**
     * Método abstracto que cada dashboard debe implementar
     * para crear su contenido específico
     */
    protected abstract void initializeContent();
}