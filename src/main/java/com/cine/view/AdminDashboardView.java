package com.cine.view;

import com.cine.model.Usuario;

import javax.swing.*;
import java.awt.*;

public class AdminDashboardView extends DashboardBase {
    // Componentes de la interfaz
    private JButton btnGestionUsuarios;
    private JButton btnGestionPeliculas;
    private JButton btnGestionFunciones;
    private JButton btnGestionClientes;
    private JButton btnReportes;

    // NUEVOS BOTONES AÑADIDOS
    private JButton btnGestionSalas;

    public AdminDashboardView(Usuario usuario) {
        super(usuario, "Panel de Administración");
        initializeContent();
    }

    /**
     * Inicializa el contenido específico del dashboard de administrador
     */
    @Override
    protected void initializeContent() {
        // Panel principal con botones de funcionalidades
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Título de bienvenida
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel lblTitulo = new JLabel("Panel de Administración", JLabel.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        mainPanel.add(lblTitulo, gbc);

        // Botones de funcionalidades
        gbc.gridwidth = 1;
        gbc.gridy = 1;

        // Fila 1
        gbc.gridx = 0;
        btnGestionUsuarios = new JButton("Gestión de Usuarios");
        btnGestionUsuarios.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(btnGestionUsuarios, gbc);

        gbc.gridx = 1;
        btnGestionPeliculas = new JButton("Gestión de Películas");
        btnGestionPeliculas.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(btnGestionPeliculas, gbc);

        // Fila 2 - NUEVA FILA AÑADIDA
        gbc.gridx = 0;
        gbc.gridy = 2;
        btnGestionSalas = new JButton("Gestión de Salas"); // NUEVO BOTÓN
        btnGestionSalas.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(btnGestionSalas, gbc);

        gbc.gridx = 1;
        btnGestionFunciones = new JButton("Gestión de Funciones");
        btnGestionFunciones.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(btnGestionFunciones, gbc);

        // Fila 3 (anteriormente Fila 2)
        gbc.gridx = 0;
        gbc.gridy = 3;
        btnGestionClientes = new JButton("Gestión de Clientes");
        btnGestionClientes.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(btnGestionClientes, gbc);

        gbc.gridx = 1;
        btnReportes = new JButton("Generar Reportes");
        btnReportes.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(btnReportes, gbc);

        add(mainPanel, BorderLayout.CENTER);
    }

    // ===== GETTERS PARA LOS BOTONES (serán usados por el controlador) =====

    public JButton getBtnGestionUsuarios() {
        return btnGestionUsuarios;
    }

    public JButton getBtnGestionPeliculas() {
        return btnGestionPeliculas;
    }

    public JButton getBtnGestionFunciones() {
        return btnGestionFunciones;
    }

    public JButton getBtnGestionClientes() {
        return btnGestionClientes;
    }

    public JButton getBtnReportes() {
        return btnReportes;
    }

    // NUEVO GETTER AÑADIDO
    public JButton getBtnGestionSalas() {
        return btnGestionSalas;
    }
}